package com.fakepresence;

import java.awt.AWTException;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.Robot;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Application pour éviter l'écran de veille en bougeant légèrement la souris.
 * Affiche une interface graphique modale pour contrôler l'activation/désactivation.
 */
public class FakePresence extends JFrame {
    
    private static final long serialVersionUID = 1L;
	private static final int MOVE_INTERVAL_SECONDS = 60; // Bouge la souris toutes les 60 secondes
    private static final int MOVE_PIXELS = 1; // Déplace la souris de 1 pixel
    
    private JLabel statusLabel;
    private JButton toggleButton;
    private JLabel infoLabel;
    
    private boolean isActive = false;
    private Robot robot;
    private ScheduledExecutorService scheduler;
    private ScheduledFuture<?> scheduledTask;
    
    public FakePresence() {
        try {
            robot = new Robot();
        } catch (AWTException e) {
            JOptionPane.showMessageDialog(null, 
                "Erreur lors de l'initialisation de Robot: " + e.getMessage(),
                "Erreur", 
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        
        scheduler = Executors.newScheduledThreadPool(1);
        initializeGUI();
    }
    
    private void initializeGUI() {
        setTitle("FakePresence - Prévention écran de veille");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setResizable(false);
        setLocationRelativeTo(null);
        
        // Gérer la fermeture de la fenêtre
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                shutdown();
            }
        });
        
        // Panel principal
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Titre
        JLabel titleLabel = new JLabel("FakePresence");
        titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 18));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        
        mainPanel.add(Box.createVerticalStrut(15));
        
        // Label de statut
        statusLabel = new JLabel("Statut: Inactif");
        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        statusLabel.setForeground(Color.RED);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(statusLabel);
        
        mainPanel.add(Box.createVerticalStrut(10));
        
        // Label d'information
        infoLabel = new JLabel("<html><center>La souris bougera toutes les " + 
                              MOVE_INTERVAL_SECONDS + " secondes<br>" +
                              "pour éviter l'écran de veille.</center></html>");
        infoLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(infoLabel);
        
        mainPanel.add(Box.createVerticalStrut(20));
        
        // Bouton toggle
        toggleButton = new JButton("Activer");
        toggleButton.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        toggleButton.setPreferredSize(new Dimension(150, 40));
        toggleButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggleButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggle();
            }
        });
        mainPanel.add(toggleButton);
        
        add(mainPanel);
        pack();
    }
    
    private void toggle() {
        if (isActive) {
            deactivate();
        } else {
            activate();
        }
    }
    
    private void activate() {
        isActive = true;
        statusLabel.setText("Statut: Actif");
        statusLabel.setForeground(new Color(0, 150, 0)); // Vert
        toggleButton.setText("Désactiver");
        
        // Planifier le mouvement périodique de la souris
        scheduledTask = scheduler.scheduleAtFixedRate(
            new Runnable() {
                @Override
                public void run() {
                    moveMouse();
                }
            },
            0, // Démarrer immédiatement
            MOVE_INTERVAL_SECONDS,
            TimeUnit.SECONDS
        );
    }
    
    private void deactivate() {
        isActive = false;
        statusLabel.setText("Statut: Inactif");
        statusLabel.setForeground(Color.RED);
        toggleButton.setText("Activer");
        
        // Annuler la tâche planifiée
        if (scheduledTask != null) {
            scheduledTask.cancel(false);
            scheduledTask = null;
        }
    }
    
    private void moveMouse() {
        try {
            Point currentLocation = MouseInfo.getPointerInfo().getLocation();
            int x = currentLocation.x;
            int y = currentLocation.y;
            
            // Déplacer légèrement la souris
            robot.mouseMove(x + MOVE_PIXELS, y);
            
            // Attendre un peu puis revenir à la position originale
            Thread.sleep(100);
            robot.mouseMove(x, y);
            
        } catch (Exception e) {
            // En cas d'erreur, continuer silencieusement
            System.err.println("Erreur lors du mouvement de la souris: " + e.getMessage());
        }
    }
    
    private void shutdown() {
        deactivate();
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(1, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
        }
        System.exit(0);
    }
    
    public static void main(String[] args) {
        // Utiliser le look and feel système
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Utiliser le look and feel par défaut si erreur
        }
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                FakePresence app = new FakePresence();
                app.setVisible(true);
            }
        });
    }
}
