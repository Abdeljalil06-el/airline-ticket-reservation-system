package airline.ticket.reservation.system.ui;

import airline.ticket.reservation.system.AppContext;
import airline.ticket.reservation.system.persistence.DataAccessException;
import java.awt.Color;
import javax.swing.*;

public class LoginPage extends javax.swing.JFrame {

    private final AppContext app;
    public LoginPage(AppContext app) {
        this.app = app;
        initComponents();
        app.rememberMe().rememberedUsername().ifPresent(name -> {
            UsernameTXT.setText(name);
            CheckBox.setSelected(true);
        });
    }

    void isEnter(JPanel btn) {
        btn.setBackground(new Color(0, 153, 255));
    }

    void isExit(JPanel btn) {
        btn.setBackground(new Color(0, 51, 204));
    }

    // <editor-fold defaultstate="collapsed" desc="Generated Code">                          
    private void initComponents() {

        SidebarBasePanel = new javax.swing.JPanel();
        SideBar = new javax.swing.JPanel();
        LogoPanel = new javax.swing.JPanel();
        LogoLabel = new javax.swing.JLabel();
        CreateAccountJP = new javax.swing.JPanel();
        CA_JL = new javax.swing.JLabel();
        ForgetPasswordJP = new javax.swing.JPanel();
        FP_JL = new javax.swing.JLabel();
        ExitJP = new javax.swing.JPanel();
        E_JL = new javax.swing.JLabel();
        MainPageBasePanel = new javax.swing.JPanel();
        WelcomeJP = new javax.swing.JLabel();
        TxtJP = new javax.swing.JLabel();
        UsernameJL = new javax.swing.JLabel();
        unJL = new javax.swing.JLabel();
        UsernameTXT = new javax.swing.JTextField();
        passJL = new javax.swing.JLabel();
        PasswordJL = new javax.swing.JLabel();
        PasswordTXT = new javax.swing.JPasswordField();
        PassowrdIconJP = new javax.swing.JPanel();
        HideIconJL = new javax.swing.JLabel();
        ShowIconJL = new javax.swing.JLabel();
        CheckBox = new javax.swing.JCheckBox();
        LoginJP = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setLocation(new java.awt.Point(500, 200));
        setResizable(false);

        SidebarBasePanel.setBackground(new java.awt.Color(204, 255, 255));
        SidebarBasePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        SideBar.setBackground(new java.awt.Color(0, 51, 255));
        SideBar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 4, true));
        SideBar.setPreferredSize(new java.awt.Dimension(400, 600));
        SideBar.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        LogoPanel.setBackground(new java.awt.Color(0, 0, 255));

        LogoLabel.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Logo.png"))); // NOI18N

        javax.swing.GroupLayout LogoPanelLayout = new javax.swing.GroupLayout(LogoPanel);
        LogoPanel.setLayout(LogoPanelLayout);
        LogoPanelLayout.setHorizontalGroup(
            LogoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, LogoPanelLayout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(LogoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        LogoPanelLayout.setVerticalGroup(
            LogoPanelLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(LogoPanelLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(LogoLabel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        SideBar.add(LogoPanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(16, 29, -1, -1));

        CreateAccountJP.setBackground(new java.awt.Color(0, 51, 204));
        CreateAccountJP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        CreateAccountJP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                CreateAccountJPMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                CreateAccountJPMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                CreateAccountJPMouseExited(evt);
            }
        });

        CA_JL.setFont(new java.awt.Font("Microsoft Sans Serif", 0, 24)); // NOI18N
        CA_JL.setForeground(new java.awt.Color(255, 255, 255));
        CA_JL.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/CreateAccount.png"))); // NOI18N
        CA_JL.setText("  Create Account");

        javax.swing.GroupLayout CreateAccountJPLayout = new javax.swing.GroupLayout(CreateAccountJP);
        CreateAccountJP.setLayout(CreateAccountJPLayout);
        CreateAccountJPLayout.setHorizontalGroup(
            CreateAccountJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(CreateAccountJPLayout.createSequentialGroup()
                .addGap(43, 43, 43)
                .addComponent(CA_JL)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        CreateAccountJPLayout.setVerticalGroup(
            CreateAccountJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, CreateAccountJPLayout.createSequentialGroup()
                .addComponent(CA_JL, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );

        SideBar.add(CreateAccountJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(4, 310, 390, -1));

        ForgetPasswordJP.setBackground(new java.awt.Color(0, 51, 204));
        ForgetPasswordJP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ForgetPasswordJP.setPreferredSize(new java.awt.Dimension(302, 52));
        ForgetPasswordJP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ForgetPasswordJPMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ForgetPasswordJPMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                ForgetPasswordJPMouseExited(evt);
            }
        });

        FP_JL.setFont(new java.awt.Font("Microsoft Sans Serif", 0, 24)); // NOI18N
        FP_JL.setForeground(new java.awt.Color(255, 255, 255));
        FP_JL.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/ForgetPassword1.png"))); // NOI18N
        FP_JL.setText(" Forget Password");
        FP_JL.setPreferredSize(new java.awt.Dimension(54, 40));

        javax.swing.GroupLayout ForgetPasswordJPLayout = new javax.swing.GroupLayout(ForgetPasswordJP);
        ForgetPasswordJP.setLayout(ForgetPasswordJPLayout);
        ForgetPasswordJPLayout.setHorizontalGroup(
            ForgetPasswordJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ForgetPasswordJPLayout.createSequentialGroup()
                .addGap(42, 42, 42)
                .addComponent(FP_JL, javax.swing.GroupLayout.PREFERRED_SIZE, 249, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(99, Short.MAX_VALUE))
        );
        ForgetPasswordJPLayout.setVerticalGroup(
            ForgetPasswordJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ForgetPasswordJPLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(FP_JL, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        SideBar.add(ForgetPasswordJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(4, 392, 390, -1));

        ExitJP.setBackground(new java.awt.Color(0, 51, 204));
        ExitJP.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        ExitJP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ExitJPMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                ExitJPMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                ExitJPMouseExited(evt);
            }
        });

        E_JL.setFont(new java.awt.Font("Microsoft Sans Serif", 0, 24)); // NOI18N
        E_JL.setForeground(new java.awt.Color(255, 255, 255));
        E_JL.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Exit.png"))); // NOI18N
        E_JL.setText("  Exit");

        javax.swing.GroupLayout ExitJPLayout = new javax.swing.GroupLayout(ExitJP);
        ExitJP.setLayout(ExitJPLayout);
        ExitJPLayout.setHorizontalGroup(
            ExitJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(ExitJPLayout.createSequentialGroup()
                .addGap(46, 46, 46)
                .addComponent(E_JL)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        ExitJPLayout.setVerticalGroup(
            ExitJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(E_JL, javax.swing.GroupLayout.DEFAULT_SIZE, 50, Short.MAX_VALUE)
        );

        SideBar.add(ExitJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(4, 473, 390, -1));

        SidebarBasePanel.add(SideBar, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 400, -1));

        MainPageBasePanel.setBackground(new java.awt.Color(204, 255, 255));
        MainPageBasePanel.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        WelcomeJP.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        WelcomeJP.setText("Welcome");
        MainPageBasePanel.add(WelcomeJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(188, 85, -1, -1));

        TxtJP.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        TxtJP.setText(" Hello! Let's get start");
        MainPageBasePanel.add(TxtJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(235, 155, -1, -1));

        UsernameJL.setBackground(new java.awt.Color(255, 255, 255));
        UsernameJL.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        UsernameJL.setText("Username :");
        MainPageBasePanel.add(UsernameJL, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 238, -1, -1));

        unJL.setBackground(new java.awt.Color(204, 255, 255));
        unJL.setText("_____________________________________________________________________________________________________________________");
        MainPageBasePanel.add(unJL, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 310, 430, -1));

        UsernameTXT.setBackground(new java.awt.Color(204, 255, 255));
        UsernameTXT.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        UsernameTXT.setToolTipText("");
        UsernameTXT.setBorder(null);
        MainPageBasePanel.add(UsernameTXT, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 280, 430, 40));

        passJL.setText("____________________________________________________________________________________________________");
        passJL.setToolTipText("");
        MainPageBasePanel.add(passJL, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 396, 430, 20));

        PasswordJL.setBackground(new java.awt.Color(255, 255, 255));
        PasswordJL.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        PasswordJL.setText("Password :");
        MainPageBasePanel.add(PasswordJL, new org.netbeans.lib.awtextra.AbsoluteConstraints(80, 332, 140, 40));

        PasswordTXT.setBackground(new java.awt.Color(204, 255, 255));
        PasswordTXT.setFont(new java.awt.Font("Segoe UI", 0, 18)); // NOI18N
        PasswordTXT.setHorizontalAlignment(javax.swing.JTextField.LEFT);
        PasswordTXT.setToolTipText("Please enter password");
        PasswordTXT.setBorder(null);
        PasswordTXT.setPreferredSize(new java.awt.Dimension(64, 21));
        PasswordTXT.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                PasswordTXTActionPerformed(evt);
            }
        });
        MainPageBasePanel.add(PasswordTXT, new org.netbeans.lib.awtextra.AbsoluteConstraints(90, 370, 430, 40));

        PassowrdIconJP.setBackground(new java.awt.Color(204, 255, 255));
        PassowrdIconJP.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        HideIconJL.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/hideIcon.png"))); // NOI18N
        HideIconJL.setText("jLabel2");
        HideIconJL.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                HideIconJLMouseClicked(evt);
            }
        });
        PassowrdIconJP.add(HideIconJL, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 40, 30));

        ShowIconJL.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/showicon.png"))); // NOI18N
        ShowIconJL.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                ShowIconJLMouseClicked(evt);
            }
        });
        PassowrdIconJP.add(ShowIconJL, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, 40, 30));

        MainPageBasePanel.add(PassowrdIconJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(520, 380, 40, 30));

        CheckBox.setBackground(new java.awt.Color(204, 255, 255));
        CheckBox.setText("Remember Me");
        MainPageBasePanel.add(CheckBox, new org.netbeans.lib.awtextra.AbsoluteConstraints(86, 418, -1, 30));

        LoginJP.setBackground(new java.awt.Color(255, 255, 255));
        LoginJP.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                LoginJPMouseClicked(evt);
            }
        });

        jButton1.setFont(new java.awt.Font("OCR A Extended", 1, 24)); // NOI18N
        jButton1.setText("Login");
        jButton1.setBorder(null);
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout LoginJPLayout = new javax.swing.GroupLayout(LoginJP);
        LoginJP.setLayout(LoginJPLayout);
        LoginJPLayout.setHorizontalGroup(
            LoginJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(LoginJPLayout.createSequentialGroup()
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 309, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
        );
        LoginJPLayout.setVerticalGroup(
            LoginJPLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jButton1, javax.swing.GroupLayout.DEFAULT_SIZE, 47, Short.MAX_VALUE)
        );

        MainPageBasePanel.add(LoginJP, new org.netbeans.lib.awtextra.AbsoluteConstraints(140, 480, -1, -1));

        SidebarBasePanel.add(MainPageBasePanel, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 10, 600, 590));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(SidebarBasePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(SidebarBasePanel, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );

        pack();
        setLocationRelativeTo(null);
        
    }// </editor-fold>    
    
    private void CreateAccountJPMouseEntered(java.awt.event.MouseEvent evt) {                                             
        
        JPanel enter = CreateAccountJP;
        isEnter(enter);
        
    }                                            

    private void CreateAccountJPMouseExited(java.awt.event.MouseEvent evt) {                                            
        
        JPanel exit = CreateAccountJP;
        isExit(exit);
        
    }                                           

    private void CreateAccountJPMouseClicked(java.awt.event.MouseEvent evt) {
        setVisible(false);
        new CreateAccount(app).setVisible(true);
    }

    /** Password reset now asks for the passport number too, so knowing a username is not enough. */
    private void ForgetPasswordJPMouseClicked(java.awt.event.MouseEvent evt) {
        JTextField usernameField = new JTextField(UsernameTXT.getText().trim());
        JTextField passportField = new JTextField();
        JPasswordField newPasswordField = new JPasswordField();
        Object[] form = {"Username:", usernameField, "Passport number:", passportField, "New password:", newPasswordField};
        int choice = JOptionPane.showConfirmDialog(this, form, "Reset password", JOptionPane.OK_CANCEL_OPTION);
        if (choice != JOptionPane.OK_OPTION) {
            return;
        }
        String username = usernameField.getText().trim();
        String passport = passportField.getText().trim();
        String newPassword = new String(newPasswordField.getPassword());
        if (username.isEmpty() || passport.isEmpty() || newPassword.isBlank()) {
            JOptionPane.showMessageDialog(this, "All fields are required to reset the password.");
            return;
        }
        try {
            if (app.auth().resetPassword(username, passport, newPassword)) {
                JOptionPane.showMessageDialog(this, "Password reset successful!");
            } else {
                JOptionPane.showMessageDialog(this, "Username and passport number do not match.");
            }
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Could not reach the database. Please try again.");
        }
    }
    private void ForgetPasswordJPMouseEntered(java.awt.event.MouseEvent evt) {                                              
        
        JPanel enter = ForgetPasswordJP;
        isEnter(enter);
        
    }                                             

    private void ForgetPasswordJPMouseExited(java.awt.event.MouseEvent evt) {                                             
        
        JPanel exit = ForgetPasswordJP;
        isExit(exit);
        
    }                                            

    private void ExitJPMouseClicked(java.awt.event.MouseEvent evt) {                                    
         
        System.exit(0);
        
        /* 
        setVisible(false);
        LoginOption lo = new LoginOption();
        lo.setVisible(rootPaneCheckingEnabled); 
        */
        
    }                                   

    private void ExitJPMouseEntered(java.awt.event.MouseEvent evt) {                                    
        
        JPanel enter = ExitJP;
        isEnter(enter);
        
    }                                   

    private void ExitJPMouseExited(java.awt.event.MouseEvent evt) {                                   
        
        JPanel exit = ExitJP;
        isExit(exit);
        
    }                                  

    private void ShowIconJLMouseClicked(java.awt.event.MouseEvent evt) {                                        
        
        PasswordTXT.setEchoChar((char)8226);
        
        JLabel si = ShowIconJL;
            si.setVisible(false);
            
        JLabel hi = HideIconJL;
            hi.setVisible(true);
        
    }                                       
 
    
    private void PasswordTXTActionPerformed(java.awt.event.ActionEvent evt) {                                            
        // TODO add your handling code here:
    }                                           

    private void LoginJPMouseClicked(java.awt.event.MouseEvent evt) {
        // the panel itself has no action; the Login button below does the work
    }

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {
        String name = UsernameTXT.getText().trim();
        String pass = new String(PasswordTXT.getPassword());
        if (name.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both username and password.");
            return;
        }
        try {
            if (!app.auth().login(name, pass)) {
                JOptionPane.showMessageDialog(this, "Username and password do not match");
                return;
            }
            if (CheckBox.isSelected()) {
                app.rememberMe().remember(name);
            } else {
                app.rememberMe().forget();
            }
            setVisible(false);
            new MainPage(app).setVisible(true);
        } catch (DataAccessException e) {
            JOptionPane.showMessageDialog(this, "Could not reach the database. Please try again.");
        }
    }

    private void HideIconJLMouseClicked(java.awt.event.MouseEvent evt) {
        PasswordTXT.setEchoChar((char) 0);
        HideIconJL.setVisible(false);
        ShowIconJL.setVisible(true);
    }

    public void clearLoginFields() {
        UsernameTXT.setText("");
        PasswordTXT.setText("");
        CheckBox.setSelected(false);
    }
    // Variables declaration - do not modify                     
    private javax.swing.JLabel CA_JL;
    private javax.swing.JCheckBox CheckBox;
    private javax.swing.JPanel CreateAccountJP;
    private javax.swing.JLabel E_JL;
    private javax.swing.JPanel ExitJP;
    private javax.swing.JLabel FP_JL;
    private javax.swing.JPanel ForgetPasswordJP;
    private javax.swing.JLabel HideIconJL;
    private javax.swing.JPanel LoginJP;
    private javax.swing.JLabel LogoLabel;
    private javax.swing.JPanel LogoPanel;
    private javax.swing.JPanel MainPageBasePanel;
    private javax.swing.JPanel PassowrdIconJP;
    private javax.swing.JLabel PasswordJL;
    private javax.swing.JPasswordField PasswordTXT;
    private javax.swing.JLabel ShowIconJL;
    private javax.swing.JPanel SideBar;
    private javax.swing.JPanel SidebarBasePanel;
    private javax.swing.JLabel TxtJP;
    private javax.swing.JLabel UsernameJL;
    private javax.swing.JTextField UsernameTXT;
    private javax.swing.JLabel WelcomeJP;
    javax.swing.JButton jButton1;
    private javax.swing.JLabel passJL;
    private javax.swing.JLabel unJL;
    // End of variables declaration
}
