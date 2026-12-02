package com.projectmanager.view;

import com.projectmanager.controller.LoginController;
import com.projectmanager.controller.LoginView;
import com.projectmanager.model.User;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

<<<<<<< HEAD
/** Вікно авторизації. */
=======
>>>>>>> 483078238387f4a3f12072c3122e6119e7ae2e96
public class LoginFrame extends JFrame implements LoginView {

    private final JTextField emailField = new JTextField(24);
    private final JPasswordField passwordField = new JPasswordField(24);
    private final JButton loginButton = new JButton("Увійти");
    private final JLabel errorLabel = new JLabel(" ");

    private LoginController controller;
    private Consumer<User> onSuccess;

    public LoginFrame() {
        super("Project Manager — вхід");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel headline = new JLabel("Project Manager");
        headline.setFont(Theme.HEADLINE_FONT);
        headline.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("<html>Увійдіть корпоративним акаунтом (@" + User.CORPORATE_DOMAIN + ").<br>"
                + "Якщо облікового запису ще немає, його буде створено автоматично.</html>");
        subtitle.setForeground(Theme.MUTED);
        errorLabel.setForeground(Theme.ERROR);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER),
                BorderFactory.createEmptyBorder(24, 28, 24, 28)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridwidth = 2; c.anchor = GridBagConstraints.WEST; c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 6, 0);
        c.gridy = 0; card.add(headline, c);
        c.gridy = 1; c.insets = new Insets(0, 0, 18, 0); card.add(subtitle, c);

        c.gridwidth = 1; c.insets = new Insets(4, 0, 4, 12); c.fill = GridBagConstraints.NONE;
        c.gridy = 2; c.gridx = 0; card.add(new JLabel("Email"), c);
        c.gridy = 3; card.add(new JLabel("Пароль"), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL; c.insets = new Insets(4, 0, 4, 0);
        c.gridy = 2; card.add(emailField, c);
        c.gridy = 3; card.add(passwordField, c);

        c.gridx = 0; c.gridwidth = 2; c.gridy = 4; c.insets = new Insets(10, 0, 0, 0);
        card.add(errorLabel, c);
        c.gridy = 5; c.fill = GridBagConstraints.NONE; c.anchor = GridBagConstraints.EAST; c.insets = new Insets(14, 0, 0, 0);
        card.add(loginButton, c);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Theme.BOARD_BG);
        root.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        root.add(card);
        setContentPane(root);

        loginButton.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginButton);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    public void setController(LoginController controller) {
        this.controller = controller;
    }

    public void setOnSuccess(Consumer<User> onSuccess) {
        this.onSuccess = onSuccess;
    }

    private void doLogin() {
        if (controller == null) {
            return;
        }
        showMessage(" ");
        loginButton.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            controller.handleLoginButton(emailField.getText(), new String(passwordField.getPassword()));
        } finally {
            loginButton.setEnabled(true);
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void showMessage(String message) {
        errorLabel.setText("<html><div style='width:320px'>" + Theme.html(message) + "</div></html>");
    }

    @Override
    public void onLoginSuccess(User user) {
        if (onSuccess != null) {
            onSuccess.accept(user);
        }
        dispose();
    }

    @Override
    public void showDomainError() {
        showMessage("Доступ дозволено лише для корпоративних акаунтів (@" + User.CORPORATE_DOMAIN + ")");
        passwordField.setText("");
        emailField.requestFocusInWindow();
    }

    @Override
    public void showError(String message) {
        showMessage(message);
        passwordField.setText("");
        passwordField.requestFocusInWindow();
    }
}
