package Design;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;


public class MainDesign extends JFrame {

    public  final Color darkColor = new Color(43, 42, 40);
    public final Color copperColor = new Color(181, 101, 29);
    public final Color hoverColor = new Color(151, 83, 15);
    public final Color mainTextColor = new Color(31, 30, 28);
    public final Color labelColor = new Color(120, 116, 109);
    public final Color fieldColor = new Color(250, 249, 247);
    public final Color borderColor = new Color(222, 218, 211);
    public final Color backgroundColor = new Color(247, 245, 241);
    public final Color selectionColor = new Color(246, 228, 210);
    public  final Color deleteColor = new Color(174, 65, 59);

    public final Font mainFont = new Font("Arial", Font.PLAIN, 13);
    public final Font boldFont = new Font("Arial", Font.BOLD, 13);
    public final Font titleFont = new Font("Arial", Font.BOLD, 25);

    protected JPanel dashboardPanel;
    protected JPanel headerPanel;
    protected JPanel sidebarPanel;
    protected JPanel pagesPanel;
    protected JPanel accountPanel = new JPanel (new FlowLayout(FlowLayout.RIGHT, 8, 5));
    protected CardLayout cardLayout;

    public MainDesign(){
        setTitle("StoneCraft");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }


    //header ng panel
    protected void createHeader() {

        headerPanel = new JPanel(new BorderLayout(20, 0));
        headerPanel.setPreferredSize(new Dimension(0, 75));
        headerPanel.setBackground(darkColor);

        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(10, 25, 10, 25)
        );

        JPanel logoPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 4)
        );

        logoPanel.setOpaque(false);

        JLabel logoIcon = new JLabel("S");
        logoIcon.setFont(new Font("Arial", Font.BOLD, 24));
        logoIcon.setForeground(Color.WHITE);
        logoIcon.setHorizontalAlignment(SwingConstants.CENTER);
        logoIcon.setOpaque(true);
        logoIcon.setBackground(copperColor);
        logoIcon.setPreferredSize(new Dimension(40, 40));

        JPanel logoTextPanel = new JPanel();
        logoTextPanel.setLayout(new BoxLayout(
                logoTextPanel, BoxLayout.Y_AXIS
        ));
        logoTextPanel.setOpaque(false);

        JLabel logoName = new JLabel("StoneCraft");
        logoName.setFont(new Font("Arial", Font.BOLD, 21));
        logoName.setForeground(Color.WHITE);

        JLabel logoTagline = new JLabel("Customer Management System");
        logoTagline.setFont(new Font("Arial", Font.PLAIN, 11));
        logoTagline.setForeground(new Color(185, 179, 168));

        logoTextPanel.add(logoName);
        logoTextPanel.add(logoTagline);

        logoPanel.add(logoIcon);
        logoPanel.add(logoTextPanel);

        accountPanel.setOpaque(false);
        headerPanel.add(logoPanel, BorderLayout.WEST);
        headerPanel.add(accountPanel, BorderLayout.EAST);
    }


    //para sa sidebar title
    protected void addSidebarTitle(String title) {

        JLabel sectionLabel = new JLabel(title);
        sectionLabel.setFont(new Font("Arial", Font.BOLD, 11));
        sectionLabel.setForeground(new Color(170, 164, 155));
        sectionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sectionLabel.setBorder(BorderFactory.createEmptyBorder(15, 10, 10, 0));

        sidebarPanel.add(sectionLabel);
    }

    public void showWarning(String message) {

        JOptionPane.showMessageDialog(
                this,
                message,
                "Invalid Input",
                JOptionPane.WARNING_MESSAGE
        );
    }

    //style ng button
    protected void styleButton(JButton button, Color background, Color foreground) {

        button.setFont(boldFont);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createEmptyBorder(9, 15, 9, 15));

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                if (background.equals(copperColor)) {
                    button.setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(background);
            }
        });
    }

    //white card for pop-ups
    public JPanel createWhiteCard() {

        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);

        panel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borderColor),
                        BorderFactory.createEmptyBorder(18, 18, 18, 18)
                )
        );

        return panel;
    }


    //combo box
    protected void styleComboBox(JComboBox<String> comboBox) {

        comboBox.setFont(mainFont);
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(mainTextColor);
    }

    protected JLabel createFormLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(boldFont);
        label.setForeground(mainTextColor);

        return label;
    }


    //textbox
    protected JTextField createFormField() {

        JTextField textField = new JTextField();
        textField.setFont(mainFont);
        textField.setBackground(fieldColor);
        textField.setForeground(mainTextColor);

        textField.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(borderColor),
                        BorderFactory.createEmptyBorder(8, 10, 8, 10)
                )
        );

        return textField;
    }


    //style ng sidebar
    protected void styleSidebarButton(JButton button) {

        button.setFont(mainFont);
        button.setForeground(Color.WHITE);
        button.setBackground(darkColor);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(190, 42));
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 5));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    //logout button design
    protected void styleSidebarLogoutButton(JButton button) {

        button.setFont(boldFont);
        button.setForeground(Color.WHITE);
        button.setBackground(deleteColor);
        button.setHorizontalAlignment(SwingConstants.LEFT);

        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        button.setPreferredSize(new Dimension(190, 42));

        button.setBorder(
                BorderFactory.createEmptyBorder(8, 12, 8, 5)
        );

        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addMouseListener(new java.awt.event.MouseAdapter() {

            @Override
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(new Color(145, 49, 44));
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(deleteColor);
            }
        });
    }

    protected JPanel createPageTitle(String title, String description) {

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(titleFont);
        titleLabel.setForeground(mainTextColor);

        JLabel descriptionLabel = new JLabel(description);
        descriptionLabel.setFont(mainFont);
        descriptionLabel.setForeground(labelColor);

        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        descriptionLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(5));
        panel.add(descriptionLabel);

        return panel;
    }

}