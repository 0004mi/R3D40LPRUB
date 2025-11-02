package com.app.load3r;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URISyntaxException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Iterator;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.datatransfer.Clipboard;
import javax.swing.JOptionPane;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.security.KeyFactory;
import java.security.Signature;
import java.security.interfaces.RSAPrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.HashSet;
import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;

public class MainApplicationForm {
   private static final String DEFAULT_LICENSE_NAME = "Username";

   private static JFrame mainFrame;
   private static JButton runButton;
   private static JButton copyCommandButton;
   private static JTextArea licenseKeyArea;
   private static JTextArea activationRequestArea;
   private static JTextArea activationResponseArea;
   private static JTextField licenseNameField;
   private static JButton generateLicenseButton;

   private static final String LOADER_PATH;
   private static final String LOADER_DIR;
   private static String[] executionCommand;
   private static String executionCommandString;

   private static final Color COLOR_BACKGROUND = new Color(245, 245, 245);
   private static final Color COLOR_TEXT_AREA = new Color(255, 255, 255);
   private static final Color COLOR_BORDER = new Color(220, 220, 220);
   private static final Color COLOR_TITLE = new Color(70, 70, 70);
   private static final Color COLOR_BUTTON_RUN = new Color(255, 103, 51);
   private static final Color COLOR_BUTTON_COPY = new Color(80, 80, 80);
   private static final Color COLOR_BUTTON_GENERATE = new Color(0, 150, 136);
   private static final Color COLOR_TEXT_LIGHT = new Color(240, 240, 240);
   private static final Color COLOR_ERROR = new Color(210, 50, 50);
   private static final byte[] DES_ENCRYPTION_KEY = "burpr0x!".getBytes();
   
   private static final String RSA_PRIVATE_KEY_2048_HEX;
    static {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(2048);
            KeyPair pair = keyGen.generateKeyPair();
            PrivateKey privateKey = pair.getPrivate();
            byte[] der = privateKey.getEncoded();
            RSA_PRIVATE_KEY_2048_HEX = bytesToHex(der);
        } catch (Exception e) {
            throw new RuntimeException("Error generating RSA key", e);
        }
    }
    
    private static final String RSA_PRIVATE_KEY_1024_HEX;
    static {
        try {
            KeyPairGenerator keyGen = KeyPairGenerator.getInstance("RSA");
            keyGen.initialize(1024);
            KeyPair pair = keyGen.generateKeyPair();
            PrivateKey privateKey = pair.getPrivate();
            byte[] der = privateKey.getEncoded();
            RSA_PRIVATE_KEY_1024_HEX = bytesToHex(der);
        } catch (Exception e) {
            throw new RuntimeException("Error generating RSA key", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02X", b));
        }
        return sb.toString();
    }

   private static final Set<String> VALID_JAR_HASHES;

   static {
      VALID_JAR_HASHES = new HashSet<>();
      VALID_JAR_HASHES.add("68b3fc8d51ee2a6a78cb371dd4ab2089d021594c68268d1b786c2affa2389f80");
      VALID_JAR_HASHES.add("ee02e5900877f47f7a4b0d89a066c4a4067e68b25beafc28684d353199d1b47e");
      VALID_JAR_HASHES.add("2f58b3516f955322fea115b99a0357b7915945fb12b5dda62bf5a6901bd2922b");
      VALID_JAR_HASHES.add("a0dba0c6c30373e793a85109088c5a2dd1f84b89cd20dd445e12220fbe44453c");
      VALID_JAR_HASHES.add("43a7e5b580a49955d787f9e121a94c2a62e857b96a35670ce8b8f27cf224391c");
      VALID_JAR_HASHES.add("abd68ff2aecb5741a1f83ea760da9de2d89868d4f72617edc7db195cbe93a3f0");
      VALID_JAR_HASHES.add("80b712c7e0197475be2cfe243decf52956a64eba7b21f18c17f71a1c3280c4ae");
      VALID_JAR_HASHES.add("5467a15a9a92d8ec0e4fb0a5ee4facaa91226c452c804a27864c631f54624d47");
      VALID_JAR_HASHES.add("526792ad9d5ea7b8e38301197dbb9ecdd835b4a54ef20ab53e6431a09d3b03cf");
      VALID_JAR_HASHES.add("5718d40d9d386912cf1c9ce18f623634be2356b742746e94e0f86728e659e612");
      VALID_JAR_HASHES.add("db85e28d54c5983b21bfb4d80d6d398a050e59f25e1d3ef3f05f1f4c204e3683");
      VALID_JAR_HASHES.add("091355b72a51264cd982107212aa9a35d92c0e1977b785515026dc984796144a");
      VALID_JAR_HASHES.add("6b039b8ccdf3c7007c3e7f6825098bc7f958b04927fad6445365b98d15102619");
      VALID_JAR_HASHES.add("c542af61f9f78f7460426b310eb44dc60e900ee3f780e8111b18acd4e48e574a");
      VALID_JAR_HASHES.add("593225dc72a767ded3621e9a1ddb57c7e23fd4a2eb537f80c204ad8b01fa32b7");
      VALID_JAR_HASHES.add("629420514488aa247727e177b2cd27a4f2b65a2f7f236aa6b9428d66095418eb");
      VALID_JAR_HASHES.add("c27ebee9a5e3964ef09cc3f91457c4a908da86459b3a87d5d444a58c7e08f46b");
      VALID_JAR_HASHES.add("97c11cbe75cab0b014408d5641074999d418738e643f247b6c93247434076df1");
      VALID_JAR_HASHES.add("4ccce3a8f0314665ccae0ccc8ce023e37d363a1dca9e10d6124a177c9f385280");
      VALID_JAR_HASHES.add("2ce560e8d5142c9f292e858b4a16006ca179d9f6a8b6e761c6e94d9bcacdceab");
      VALID_JAR_HASHES.add("ab24efbc4122645b6246f3ccf0872e465cc128e3b8d057bd83c97dc2bb0863ce");
      VALID_JAR_HASHES.add("6287294ae8575a1aa79cc461194563b047849fa1413a7995034f5e1715298bc0");
      VALID_JAR_HASHES.add("267b1a328e908b1982d52cd6e88fe25fb60e64bc56694ec096faac67ae9c3de8");
      VALID_JAR_HASHES.add("79a93fd7ea52ece4f41a653ff0eae93296b32ade9723f4ba1ca3ab57c0b35ff7");
      VALID_JAR_HASHES.add("446efae52ce6227846d050ab05f4a93501f096c3211988fc2b971eb775c43238");
      VALID_JAR_HASHES.add("e375701cce26421e816b30a5f6ad9a282bad481a74dfc8cf49c955b3b63ea8fa");
      VALID_JAR_HASHES.add("f8c51b103f290c03d1787d8a1189ff97a2e57e8ade1cf9558ad2345613c3503c");
      VALID_JAR_HASHES.add("da73afdc592ae1917cd9d03e685cdaa91dd1c8536a96dc02dade2429be1fef18");
      VALID_JAR_HASHES.add("02ddfeb5270c6cdad9236a85fa4c2de35921a2ef1a3f9427df7bfa213ee7f472");
      VALID_JAR_HASHES.add("17cccd376469b50b63b71fc17c0b0c908598fbff931f229a835ab2f814db4c97");
      VALID_JAR_HASHES.add("86a88edf0a3f030e9b5c7e64657b588ff821642de62cae82e86ab7c075cb3252");
      VALID_JAR_HASHES.add("52dc72857697a55a7d6279babe71d8c6bf9312745abb5647539eb7c5c526bbfd");
      VALID_JAR_HASHES.add("2e7e24ae1a9ac644401deb275e86e39603621df2fb4a119a9dec7468c789bb7a");
      VALID_JAR_HASHES.add("cf73c2067732753c17e9448664aec0ec09496ce099f6908b5d5de673596eab64");
      VALID_JAR_HASHES.add("7abbaf445df988b4a44ec3ebfd82e829eccd8ee23ca4504b9220348141d24868");
      VALID_JAR_HASHES.add("d405c0557b1e9502aa2ac8d344954ddeb050a5245e4c7dddd2e9486a1a7d4027");
      VALID_JAR_HASHES.add("3c8fdf9018760bdcd8b5170ef076151ea2c966047d8789f944b72a726101adf8");
      VALID_JAR_HASHES.add("3f9926ad21d9ce70d140efc35133d36034d37a14f95c92a0eefda356fffb6725");
      VALID_JAR_HASHES.add("c2d099dffec9bf28120a46b88b7225d9a8e94aeb933d3c0779525ae201850cfc");
      VALID_JAR_HASHES.add("6ea7dcb9b5a9bf6e7972a12edd7712d2c66390fa7742814fe92deedcad858712");
      VALID_JAR_HASHES.add("584ac1348b2b9fa19df25216a89d0b3edd54f3a516522e0b06458dffd26801c0");
      VALID_JAR_HASHES.add("205c37f32a6f88636433c73462a2b942ad0bf8f8d7e7d65035655855c515dfa3");
      VALID_JAR_HASHES.add("34f13701040e5d93fc2ce1cad9100de8fbee0374d0ec8c973d208799ece65190");
      VALID_JAR_HASHES.add("15911460200974a696cd1e6435e72ec05e04655bf9c126bebb8579fe0fe2b26b");
      VALID_JAR_HASHES.add("7b6aa94db3ae7996eba9e86c1b1d45c86426989439edef42057f35cb8e5ec4c0");
      VALID_JAR_HASHES.add("630bb21709c2e0bbf394f060b35b33ebecf99dad48f7f52b3b4700c998c0390b");
      VALID_JAR_HASHES.add("e18ea05515c5ca488bb0dc763bcfbba42d6d5d6ea7490531e2e92cbc9762e054");
      VALID_JAR_HASHES.add("795b6a9591d6d70d74b542a5a9dc0549bc769095b9844b5fcaaeccb81b0d4b84");
      VALID_JAR_HASHES.add("8a7fedd4f48a3d1aa9eb7a914b6e9087b4e9d90c9e85f329b9ca13e00597ad89");
      VALID_JAR_HASHES.add("41361e88cda1c99a6f4aee68136c2b36b177a85929e0926741fb4e837049a990");
      VALID_JAR_HASHES.add("3695aaadd51ac4fbd4e0ed8ca652d345f9ea381db20bfcd0271ee8f6cb632825");
      VALID_JAR_HASHES.add("06554041ee8a2e7f531d525393eac36682de01b216f08037ac3a52eb13e10cba");
      VALID_JAR_HASHES.add("08ca046c79175fb39a00e34b20485fac75daa4be6bfe5c5265e529addc5ace4f");
      VALID_JAR_HASHES.add("108cfe9cc88b92b84ee773163458026c84fec54dcfc061f6eb5f4eb6ebef621e");
      VALID_JAR_HASHES.add("d7b08e43d75e624ce669705b8356ab0f705063b977599f456a42d7cd3c609abf");
      VALID_JAR_HASHES.add("2191e544d170c6bb400c58b4b32981979fa37487674897c84dfe94c3b8431ec4");
      VALID_JAR_HASHES.add("7ac64ecb591376033baac4c13130e1e87b460945fb3305144d40b06a66f3be35");
      VALID_JAR_HASHES.add("3fdce71dd1a62ba10bc5f1250c00093b57ba11a6caf89ea02cfb1c1619f7ac69");
      VALID_JAR_HASHES.add("5688a11be263037f7043567bad1c1e9e0830402353820f70822def175b408ba0");
      VALID_JAR_HASHES.add("5cd306231c8271b7cabc8ba48c32409ae9b4a92e44c0d6a835d1953b2a8b39b7");
      VALID_JAR_HASHES.add("4f69a2842fc4f4fd80443b3768de80720eb65bceb3351e2b4e39e0ae21a5dda5");
      VALID_JAR_HASHES.add("3446d5b77281a80caf4a4c6350824196131d9bff7046925996d0ae5c87409b5c");
      VALID_JAR_HASHES.add("0e04089e6bbc7e0e99ac196979c13328743ea220b7a3448ff2ac9ee078ab83e5");
      VALID_JAR_HASHES.add("84b8aef7fad832a69be0392f0e31111f111cda0717a065941de1170952dacd31");
      VALID_JAR_HASHES.add("aff8fb9c04f277c19b7e82cd6f2e71d7fe4155e46fe41ffc462d5f3d4c1a0a84");
      VALID_JAR_HASHES.add("a53bb3db23a6e26aadd92ef8331802c755be988bb5624bfa8534b572b4a3b762");
      VALID_JAR_HASHES.add("397f9ae556572fb8caf5789f6a2c9faf92088551e30e99cca1dd030d51f0ff91");
      VALID_JAR_HASHES.add("c76b3dbe864bfb102f044b3e9879cb8cb97dc2bd8ca82d0b4d5846f8760e28c2");
      VALID_JAR_HASHES.add("e5b2041dbcbedb08b52ed4ffa95c5466ab44aa8bc57e74b3a3eefd5401b5e752");
      VALID_JAR_HASHES.add("8dc5e4db4076a339317ae2f7db7c386fb5958071d037ec24878f39c12ce24b06");
      VALID_JAR_HASHES.add("6c6d7e535eaa44d9c71e18e5a1420cc411fbff3291a346f7b445f579bb0294be");
      VALID_JAR_HASHES.add("2561b488d9d026032a36c312648cc50a6b2ce8986f67dafb9451ee5f8ebedcc8");
      VALID_JAR_HASHES.add("779ebbe6955b41509f425d10df291431d1184285475116a05fed9f3a475ab6d0");
      VALID_JAR_HASHES.add("3be072a648a364f8431fe5104dd88420b29231762ff4a21c3429060709f87051");
      VALID_JAR_HASHES.add("330d2c1ad5f1f87c8360e71bff506de15c045ea3a21c5df969477e5dbc352d6d");
      VALID_JAR_HASHES.add("f0209eff1fbed1d8df2cf73f8600e5e2190a7b1a4871fd6d554edcfa4297741a");
      VALID_JAR_HASHES.add("cca2a298f7802bdc821cf1cc21666898b6a67908e998ccc3de36e85f7f450cc9");
      VALID_JAR_HASHES.add("990596457f046b4bc0fd2c35ae3821be79d8e629c3d162482f2092cc0ca1450f");
      VALID_JAR_HASHES.add("19c61c70f5c6ef171bb3b087a4aa26cdf4f387e76d9a54e6b9134d194bdca978");
      VALID_JAR_HASHES.add("52a28705f83b08e13dc7c410415a95b2f971d0096727ff8885b8873837eb9c80");
   }

   static {
      String tempLoaderPath = null;
      String tempLoaderDir = null;
      String[] tempExecutionCommand = null;
      String tempExecutionCommandString = null;

      try {
         String path;
         if (SystemUtils.isWindowsOS()) {
            path = MainApplicationForm.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath().substring(1);
         } else {
            path = MainApplicationForm.class.getProtectionDomain().getCodeSource().getLocation().toURI().getPath();
         }
         tempLoaderPath = path;
         tempLoaderDir = (new File(tempLoaderPath)).getParent();
         if (tempLoaderDir == null) {
             tempLoaderDir = ".";
         }

         tempExecutionCommand = SystemUtils.buildExecutionCommand(tempLoaderDir, tempLoaderPath, VALID_JAR_HASHES);
         tempExecutionCommandString = SystemUtils.getCommandString(tempExecutionCommand);

      } catch (URISyntaxException e) {
         System.err.println("Critical Error: Could not determine loader path.");
         e.printStackTrace();
         tempExecutionCommand = new String[]{"initialization_error"};
         tempExecutionCommandString = "initialization_error: Could not get path.";
         if (tempLoaderPath == null) tempLoaderPath = "error_path";
         if (tempLoaderDir == null) tempLoaderDir = "error_dir";

      } catch (Exception e) {
         System.err.println("Critical Error during initialization: " + e.getMessage());
         e.printStackTrace();
         tempExecutionCommand = new String[]{"initialization_error"};
         tempExecutionCommandString = "initialization_error: " + e.getMessage();
         if (tempLoaderPath == null) tempLoaderPath = "error_path";
         if (tempLoaderDir == null) tempLoaderDir = "error_dir";
      } finally {
          LOADER_PATH = (tempLoaderPath != null) ? tempLoaderPath : "error_path_null";
          LOADER_DIR = (tempLoaderDir != null) ? tempLoaderDir : "error_dir_null";
          executionCommand = (tempExecutionCommand != null) ? tempExecutionCommand : new String[]{"init_cmd_error"};
          executionCommandString = (tempExecutionCommandString != null) ? tempExecutionCommandString : "init_cmd_string_error";
      }
   }

   public static void main(String[] args) {
      try {
         for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
            if ("Nimbus".equals(info.getName())) {
               UIManager.setLookAndFeel(info.getClassName());
               break;
            }
         }
      } catch (Exception e) {
         try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
         catch (Exception ex) { ex.printStackTrace(); }
      }

      mainFrame = new JFrame("BurpLoad3r");
      licenseNameField = new JTextField(DEFAULT_LICENSE_NAME);
      licenseKeyArea = new JTextArea(CryptoUtils.generateLicense(licenseNameField.getText()));
      activationRequestArea = new JTextArea();
      activationResponseArea = new JTextArea();
      runButton = new JButton("Run App");
      copyCommandButton = new JButton("Copy Command");
      generateLicenseButton = new JButton("Generate License");

      Font titleFont = new Font("Segoe UI", Font.BOLD, 14);
      Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);
      Font monoFont = new Font("Monospaced", Font.PLAIN, 12);
      Font defaultFont = new Font("Segoe UI", Font.PLAIN, 12);

      mainFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
      mainFrame.setMinimumSize(new Dimension(800, 600));
      mainFrame.setLocationRelativeTo(null);
      mainFrame.getContentPane().setBackground(COLOR_BACKGROUND);

      Border textAreaBorder = BorderFactory.createCompoundBorder(
          BorderFactory.createLineBorder(COLOR_BORDER, 1),
          BorderFactory.createEmptyBorder(8, 8, 8, 8)
      );

      licenseNameField.setFont(defaultFont);
      licenseNameField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(COLOR_BORDER, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
      licenseNameField.setBackground(COLOR_TEXT_AREA);
      licenseNameField.setForeground(new Color(50, 50, 50));
      licenseNameField.setCaretColor(COLOR_BUTTON_RUN);
      licenseNameField.setSelectionColor(COLOR_BUTTON_RUN.brighter());
      licenseNameField.setSelectedTextColor(Color.WHITE);

      configureTextArea(licenseKeyArea, monoFont, textAreaBorder, false);
      configureTextArea(activationRequestArea, monoFont, textAreaBorder, true);
      configureTextArea(activationResponseArea, monoFont, textAreaBorder, false);

      styleButton(runButton, buttonFont, COLOR_BUTTON_RUN, COLOR_TEXT_LIGHT);
      styleButton(copyCommandButton, buttonFont, COLOR_BUTTON_COPY, COLOR_TEXT_LIGHT);
      styleButton(generateLicenseButton, buttonFont, COLOR_BUTTON_GENERATE, COLOR_TEXT_LIGHT);

      JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
      mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
      mainPanel.setBackground(COLOR_BACKGROUND);

      JPanel contentPanel = new JPanel(new GridBagLayout());
      contentPanel.setOpaque(false);

      GridBagConstraints gbc = new GridBagConstraints();
      gbc.fill = GridBagConstraints.BOTH;
      gbc.weightx = 1.0;

      gbc.gridy = 0; gbc.weighty = 0.45; gbc.insets = new Insets(0, 0, 10, 0);
      contentPanel.add(createTopPanel(titleFont), gbc);

      gbc.gridy = 1; gbc.weighty = 0.55; gbc.insets = new Insets(0, 0, 0, 0);
      JPanel responsePanel = createTitledPanel("Activation Response", titleFont, new JScrollPane(activationResponseArea));
      contentPanel.add(responsePanel, gbc);

      mainPanel.add(contentPanel, BorderLayout.CENTER);

      JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
      bottomPanel.setOpaque(false);

      String errorMessage = getErrorMessage();
      if (errorMessage != null) {
          JLabel errorLabel = new JLabel(errorMessage);
          errorLabel.setForeground(COLOR_ERROR);
          errorLabel.setFont(titleFont);
          bottomPanel.add(errorLabel);
      } else {
          runButton.setPreferredSize(new Dimension(180, 40));
          copyCommandButton.setPreferredSize(new Dimension(180, 40));
          bottomPanel.add(runButton);
          bottomPanel.add(copyCommandButton);
      }
      mainPanel.add(bottomPanel, BorderLayout.SOUTH);

      addListeners();

      mainFrame.add(mainPanel);
      mainFrame.setVisible(true);
   }

   private static void configureTextArea(JTextArea textArea, Font font, Border border, boolean isEditable) {
        textArea.setFont(font);
        textArea.setBorder(border);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        textArea.setEditable(isEditable);
        textArea.setBackground(isEditable ? COLOR_TEXT_AREA : new Color(238, 238, 238));
        textArea.setForeground(new Color(50, 50, 50));
        textArea.setCaretColor(COLOR_BUTTON_RUN);
        textArea.setSelectionColor(COLOR_BUTTON_RUN.brighter());
        textArea.setSelectedTextColor(Color.WHITE);
   }

   private static void styleButton(JButton button, Font font, Color background, Color foreground) {
        button.setFont(font);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFocusable(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(background.darker(), 1),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        button.addMouseListener(new MouseAdapter() {
            Color originalBg = button.getBackground();
            @Override public void mouseEntered(MouseEvent e) { if(button.isEnabled()) button.setBackground(originalBg.brighter()); }
            @Override public void mouseExited(MouseEvent e) { if(button.isEnabled()) button.setBackground(originalBg); }
        });
   }

   private static JPanel createTopPanel(Font titleFont) {
        JPanel topPanel = new JPanel(new GridBagLayout());
        topPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;

        gbc.gridx = 0; gbc.weightx = 0.5; gbc.insets = new Insets(0, 0, 0, 5);
        JPanel licenseContentPanel = new JPanel();
        licenseContentPanel.setLayout(new BoxLayout(licenseContentPanel, BoxLayout.Y_AXIS));
        licenseContentPanel.setOpaque(false);

        JPanel nameButtonPanel = new JPanel(new BorderLayout(5, 0));
        nameButtonPanel.setOpaque(false);
        nameButtonPanel.add(licenseNameField, BorderLayout.CENTER);
        generateLicenseButton.setPreferredSize(new Dimension(150, 25));
        styleButton(generateLicenseButton, new Font("Segoe UI", Font.BOLD, 12), COLOR_BUTTON_GENERATE, COLOR_TEXT_LIGHT);
        nameButtonPanel.add(generateLicenseButton, BorderLayout.EAST);
        nameButtonPanel.setBorder(new EmptyBorder(0, 0, 5, 0));

        licenseContentPanel.add(nameButtonPanel);
        licenseContentPanel.add(new JScrollPane(licenseKeyArea) {{
            setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
            setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        }});
        JPanel licensePanel = createTitledPanel("License Info", titleFont, licenseContentPanel);
        topPanel.add(licensePanel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.5; gbc.insets = new Insets(0, 5, 0, 0);
        JPanel requestPanel = createTitledPanel("Activation Request", titleFont, new JScrollPane(activationRequestArea) {{
             setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
             setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        }});
        topPanel.add(requestPanel, gbc);

        return topPanel;
   }

   private static JPanel createTitledPanel(String title, Font font, Component content) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        panel.setOpaque(false);
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(font);
        titleLabel.setForeground(COLOR_TITLE);
        titleLabel.setBorder(new EmptyBorder(0, 2, 0, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);
        return panel;
   }

   private static String getErrorMessage() {
        if (executionCommandString == null || executionCommandString.isEmpty() || executionCommand == null || executionCommand.length == 0) {
            return "Error: Could not initialize execution command.";
        }
        if (executionCommandString.contains("target_jar_not_found")) {
           return "Error: Target JAR (burpsuite_pro_*.jar) not found.";
        } else if (executionCommandString.contains("hash_mismatch_error")) {
           return "Error: Selected/Found JAR hash is invalid or modified.";
        } else if (executionCommandString.contains("Cannot find java")) {
           return "Error: Cannot find Java. Place JDK/JRE nearby.";
        } else if (executionCommandString.contains("not supported")) {
           return "Error: Java version unsupported. Use Java 9 or newer.";
        } else if (executionCommandString.contains("jar_selection_cancelled")) {
            return "Error: JAR file selection was cancelled.";
        } else if (executionCommandString.contains("initialization_error")) {
            return "Error: Initialization failed. Check console.";
        } else if (executionCommandString.toLowerCase().contains("error")) {
             return executionCommandString;
        }
        return null;
   }

   private static void addListeners() {
        runButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
               if (!runButton.isEnabled() || executionCommand == null || executionCommand.length == 0 || getErrorMessage() != null) return;
               try {
                  Runtime.getRuntime().exec(executionCommand);
               } catch (IOException ex) {
                  ex.printStackTrace();
                  JOptionPane.showMessageDialog(mainFrame, "Failed to run command: \n" + ex.getMessage(), "Execution Error", JOptionPane.ERROR_MESSAGE);
               }
            }
        });

        copyCommandButton.addActionListener(e -> {
              if (executionCommandString != null && !executionCommandString.isEmpty() && getErrorMessage() == null) {
                  StringSelection selection = new StringSelection(executionCommandString);
                  Toolkit.getDefaultToolkit().getSystemClipboard().setContents(selection, null);
                  JOptionPane.showMessageDialog(mainFrame, "Command copied to clipboard!");
              } else {
                  JOptionPane.showMessageDialog(mainFrame, "No valid command to copy.", "Error", JOptionPane.WARNING_MESSAGE);
              }
          });

        generateLicenseButton.addActionListener(e -> {
            String name = licenseNameField.getText();
            if (name == null || name.trim().isEmpty()) {
                JOptionPane.showMessageDialog(mainFrame, "Please enter a license name.", "Input Needed", JOptionPane.WARNING_MESSAGE);
                return;
            }
            licenseKeyArea.setText(CryptoUtils.generateLicense(name.trim()));
            JOptionPane.showMessageDialog(mainFrame, "New license generated for '" + name.trim() + "'.");
        });

        activationRequestArea.getDocument().addDocumentListener(new DocumentListener() {
           private void updateResponse() { activationResponseArea.setText(CryptoUtils.generateActivation(activationRequestArea.getText())); }
           @Override public void insertUpdate(DocumentEvent e) { updateResponse(); }
           @Override public void removeUpdate(DocumentEvent e) { updateResponse(); }
           @Override public void changedUpdate(DocumentEvent e) { updateResponse(); }
        });
   }

   static class CryptoUtils {

       private static final String SIGNATURE_ALGO_SHA256 = "SHA256withRSA";
       private static final String SIGNATURE_ALGO_SHA1 = "SHA1withRSA";
       private static final String KEY_ALGO_RSA = "RSA";
       private static final String CRYPTO_ALGO_DES = "DES";

        public static String generateActivation(String requestString) {
          if (requestString == null || requestString.trim().isEmpty()) return "";
          ArrayList<String> requestData = decodeActivationRequest(requestString);
          if (requestData == null) return "Error: Invalid activation request format.";

          ArrayList<String> dataList = new ArrayList<>();
          dataList.add("0.4315672535134567"); dataList.add(requestData.get(0)); dataList.add("activation");
          dataList.add(requestData.get(1)); dataList.add("True"); dataList.add("");
          dataList.add(requestData.get(2)); dataList.add(requestData.get(3));

          String sig256 = createSignature(RSA_PRIVATE_KEY_2048_HEX, getSignatureData(dataList), SIGNATURE_ALGO_SHA256);
          if (sig256 == null) return "Error signing SHA256";
          dataList.add(sig256);

          String sig1 = createSignature(RSA_PRIVATE_KEY_1024_HEX, getSignatureData(dataList), SIGNATURE_ALGO_SHA1);
          if (sig1 == null) return "Error signing SHA1";
          dataList.add(sig1);

          String result = encodeAndEncryptData(dataList);
          return result != null ? result : "Error encoding/encrypting";
        }

        public static String generateLicense(String licenseHolderName) {
          ArrayList<String> dataList = new ArrayList<>();
          dataList.add(generateRandomID(32)); dataList.add("license"); dataList.add(licenseHolderName);
          dataList.add("4102415999000"); dataList.add("1"); dataList.add("full");

          String sig256 = createSignature(RSA_PRIVATE_KEY_2048_HEX, getSignatureData(dataList), SIGNATURE_ALGO_SHA256);
          if (sig256 == null) return "Error signing SHA256";
          dataList.add(sig256);

          String sig1 = createSignature(RSA_PRIVATE_KEY_1024_HEX, getSignatureData(dataList), SIGNATURE_ALGO_SHA1);
          if (sig1 == null) return "Error signing SHA1";
          dataList.add(sig1);

          String result = encodeAndEncryptData(dataList);
          return result != null ? result : "Error encoding/encrypting";
        }

        private static byte[] getSignatureData(List<String> list) {
          try (ByteArrayOutputStream byteArray = new ByteArrayOutputStream()) {
             for (String s : list) { byteArray.write(s.getBytes()); byteArray.write(0); }
             return byteArray.toByteArray();
          } catch (IOException e) { throw new RuntimeException("Failed to build signature data", e); }
        }

        private static String createSignature(String privateKeyHex, byte[] inputData, String algorithm) {
          try {
             RSAPrivateKey privateKey = getPrivateKeyFromHex(privateKeyHex);
             if (privateKey == null) return null;
             Signature sign = Signature.getInstance(algorithm);
             sign.initSign(privateKey);
             sign.update(inputData);
             byte[] signature = sign.sign();
             return Base64.getEncoder().encodeToString(signature);
          } catch (Exception e) { e.printStackTrace(); return null; }
        }

        private static RSAPrivateKey getPrivateKeyFromHex(String keyHex) {
          try {
             BigInteger hex = new BigInteger(keyHex, 16);
             return getPrivateKeyFromBytes(hex.toByteArray());
          } catch (NumberFormatException e) { e.printStackTrace(); return null; }
        }

        private static RSAPrivateKey getPrivateKeyFromBytes(byte[] keyBytes) {
          try {
             KeyFactory keyFactory = KeyFactory.getInstance(KEY_ALGO_RSA);
             PKCS8EncodedKeySpec pkcs8Spec = new PKCS8EncodedKeySpec(keyBytes);
             return (RSAPrivateKey) keyFactory.generatePrivate(pkcs8Spec);
          } catch (InvalidKeySpecException | NoSuchAlgorithmException e) { e.printStackTrace(); return null; }
        }

        private static String generateRandomID(int length) {
          String CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ1234567890";
          StringBuilder str = new StringBuilder(length);
          Random rnd = new Random();
          for (int i = 0; i < length; i++) {
             str.append(CHARS.charAt(rnd.nextInt(CHARS.length())));
          }
          return str.toString();
        }

        private static String encodeAndEncryptData(List<String> list) {
          try (ByteArrayOutputStream byteArray = new ByteArrayOutputStream()) {
             for (int i = 0; i < list.size() - 1; ++i) { byteArray.write(list.get(i).getBytes()); byteArray.write(0); }
             byteArray.write(list.get(list.size() - 1).getBytes());
             byte[] encryptedData = cryptDES(byteArray.toByteArray(), Cipher.ENCRYPT_MODE);
             return encryptedData != null ? Base64.getEncoder().encodeToString(encryptedData) : null;
          } catch (Exception e) { e.printStackTrace(); return null; }
        }

        private static ArrayList<String> decodeActivationRequest(String activationRequest) {
          try {
             ArrayList<String> params = decryptAndSplitData(activationRequest);
             return (params != null && params.size() == 5) ? params : null;
          } catch (Exception e) { e.printStackTrace(); return null; }
        }

        private static ArrayList<String> decryptAndSplitData(String data) {
          try {
             byte[] decodedBytes = Base64.getDecoder().decode(data);
             byte[] rawBytes = cryptDES(decodedBytes, Cipher.DECRYPT_MODE);
             if (rawBytes == null) return null;
             ArrayList<String> params = new ArrayList<>();
             int from = 0;
             for (int i = 0; i < rawBytes.length; ++i) {
                if (rawBytes[i] == 0) { params.add(new String(rawBytes, from, i - from)); from = i + 1; }
             }
             params.add(new String(rawBytes, from, rawBytes.length - from));
             return params;
          } catch (IllegalArgumentException e) { e.printStackTrace(); return null;
          } catch (Exception e) { e.printStackTrace(); return null; }
        }

        private static byte[] cryptDES(byte[] inputBytes, int mode) {
          try {
             SecretKeySpec keySpec = new SecretKeySpec(DES_ENCRYPTION_KEY, CRYPTO_ALGO_DES);
             Cipher cipher = Cipher.getInstance(CRYPTO_ALGO_DES);
             cipher.init(mode, keySpec);
             return cipher.doFinal(inputBytes);
          } catch (Exception e) {
              System.err.println("DES " + (mode == Cipher.ENCRYPT_MODE ? "Encryption" : "Decryption") + " failed: " + e.getMessage());
              e.printStackTrace();
              return null;
          }
        }
   }

   static class SystemUtils {

        public static BufferedReader executeSystemCommand(String[] command) {
          try {
             Process proc = new ProcessBuilder(command).start();
             return new BufferedReader(new InputStreamReader(proc.getErrorStream()));
          } catch (Exception e) { e.printStackTrace(); return null; }
        }

        public static int findJavaVersion(String javaPath) {
          String[] command = {javaPath, "-version"};
          BufferedReader reader = executeSystemCommand(command);
          if (reader == null) return 0;
          try {
             String line;
             while ((line = reader.readLine()) != null) {
                if (line.contains("version")) {
                   String versionString = line.split("\"")[1];
                   String[] versionParts = versionString.split("[.\\-]");
                   return "1".equals(versionParts[0]) ? Integer.parseInt(versionParts[1]) : Integer.parseInt(versionParts[0]);
                }
             }
          } catch (IOException | NumberFormatException e) { e.printStackTrace();
          } finally { try { reader.close(); } catch (IOException e) { e.printStackTrace(); } }
          System.err.println("Warning: cannot get Java version of '" + javaPath + "'!");
          return 0;
        }

       public static List<Path> findApplicationJarPaths(String loaderDir) {
           List<Path> foundPaths = new ArrayList<>();
           try (DirectoryStream<Path> dirStream = Files.newDirectoryStream(Paths.get(loaderDir), "burpsuite_pro_*.jar")) {
               for (Path path : dirStream) { foundPaths.add(path); }
           } catch (IOException e) { System.err.println("Error searching for JAR files: " + e.getMessage()); e.printStackTrace(); }
           return foundPaths;
       }

        public static String calculateFileSHA256(String filePath) {
          try (FileInputStream fis = new FileInputStream(filePath)) {
             MessageDigest digest = MessageDigest.getInstance("SHA-256");
             byte[] byteArray = new byte[4096];
             int bytesCount;
             while ((bytesCount = fis.read(byteArray)) != -1) { digest.update(byteArray, 0, bytesCount); }
             byte[] bytes = digest.digest();
             StringBuilder sb = new StringBuilder(bytes.length * 2);
             for (byte b : bytes) { sb.append(String.format("%02x", b)); }
             return sb.toString();
          } catch (NoSuchAlgorithmException | IOException e) { e.printStackTrace(); return "hash_calculation_error"; }
        }

        public static boolean isWindowsOS() {
          return System.getProperty("os.name").toLowerCase(Locale.US).startsWith("win");
        }

       public static String[] buildExecutionCommand(String loaderDir, String loaderPath, Set<String> validHashes) {
           String javaExecutablePath = findJavaExecutable(loaderDir);
           if (javaExecutablePath == null) return new String[]{"Cannot find java"};

           int javaVersion = findJavaVersion(javaExecutablePath);
           if (javaVersion == 0) return new String[]{"Cannot find java version"};
           if (javaVersion < 9) return new String[]{"not supported"};

           List<Path> jarPaths = findApplicationJarPaths(loaderDir);
           String targetJarPath;

           if (jarPaths.isEmpty()) {
               return new String[]{"target_jar_not_found"};
           } else if (jarPaths.size() == 1) {
               targetJarPath = jarPaths.get(0).toString();
               System.out.println("\u001b[32mSuccess\u001b[0m: Found single target JAR: " + targetJarPath);
           } else {
               List<String> fileNames = new ArrayList<>();
               for(Path p : jarPaths) { fileNames.add(p.getFileName().toString()); }

               Object selectedValue = JOptionPane.showInputDialog(null,
                   "Multiple JAR files found. Please select one:", "Select Target JAR",
                   JOptionPane.QUESTION_MESSAGE, null, fileNames.toArray(), fileNames.get(0));

               if (selectedValue == null) return new String[]{"jar_selection_cancelled"};

               String selectedFileName = (String) selectedValue;
               Path selectedPath = null;
               for(Path p : jarPaths) { if (p.getFileName().toString().equals(selectedFileName)) { selectedPath = p; break; } }

               if (selectedPath == null) return new String[]{"target_jar_not_found"};
               targetJarPath = selectedPath.toString();
               System.out.println("User selected JAR: " + targetJarPath);
           }

           String actualJarHash = calculateFileSHA256(targetJarPath);
           if (!validHashes.contains(actualJarHash.toLowerCase(Locale.US))) {
               System.err.println("SHA-256 Hash Mismatch! The selected/found JAR file is not recognized.");
               System.err.println("Actual:   " + actualJarHash);
               return new String[]{"hash_mismatch_error"};
           } else {
               System.out.println("\u001b[32mSuccess\u001b[0m: Hash match confirmed for selected JAR.");
           }

           ArrayList<String> cmdList = new ArrayList<>();
           cmdList.add(javaExecutablePath);
           if (javaVersion == 16) cmdList.add("--illegal-access=permit");
           if (javaVersion >= 17) {
               cmdList.add("--add-opens=java.desktop/javax.swing=ALL-UNNAMED");
               cmdList.add("--add-opens=java.base/java.lang=ALL-UNNAMED");
               cmdList.add("--add-opens=java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED");
               cmdList.add("--add-opens=java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED");
               cmdList.add("--add-opens=java.base/jdk.internal.org.objectweb.asm.Opcodes=ALL-UNNAMED");
           }
           cmdList.add("-javaagent:" + loaderPath);
           cmdList.add("-noverify");
           cmdList.add("-jar");
           cmdList.add(targetJarPath);
           return cmdList.toArray(new String[0]);
       }

       public static String getCommandString(String[] commandArray) {
            if (commandArray == null || commandArray.length == 0) return "";
            if (commandArray.length == 1 && (commandArray[0].contains("error") || commandArray[0].contains("not found") || commandArray[0].contains("cancelled") || commandArray[0].contains("supported") || commandArray[0].contains("Cannot find"))) {
                return commandArray[0];
            }
           StringBuilder cmdBuilder = new StringBuilder();
           for (String part : commandArray) { cmdBuilder.append("\"").append(part.replace("\"", "\\\"")).append("\" "); }
           return cmdBuilder.toString().trim();
       }

        private static boolean checkFileExecutable(File file) {
          if (file.exists() && !file.isDirectory()) {
             if (!file.canExecute()) {
                System.err.println("Warning: '" + file.getPath() + "' is not executable!");
                return false;
             } else {
                System.out.println("\u001b[32mSuccess\u001b[0m: Found executable at '" + file.getPath() + "'");
                return true;
             }
          }
          return false;
        }

        private static String findExecutableInPath(String path) {
          File file = new File(path);
          if (checkFileExecutable(file)) return file.getPath();
          if (isWindowsOS()) {
             File fileExe = new File(path + ".exe");
             if (checkFileExecutable(fileExe)) return fileExe.getPath();
          }
          return null;
        }

       private static String findJavaExecutable(String loaderDir) {
           String separator = File.separator;
           String[] searchPaths = {
               loaderDir + separator + "bin",
               loaderDir + separator + "jre" + separator + "bin",
               loaderDir + separator + "jdk" + separator + "bin",
               System.getProperty("java.home") + separator + "bin"
           };
           String javaPath = null;
           for(String dirPath : searchPaths) {
               javaPath = findExecutableInPath(dirPath + separator + "java");
               if (javaPath != null) { return javaPath; }
               try {
                   Path dir = Paths.get(dirPath);
                   if (Files.exists(dir)) {
                       try (DirectoryStream<Path> dirStream = Files.newDirectoryStream(dir, "java[0-9]{1,2}")) {
                           for (Path path : dirStream) {
                               if (!Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS) && Files.isExecutable(path)) {
                                   System.out.println("Found versioned Java at: " + path);
                                   return path.toString();
                               }
                           }
                       }
                   }
               } catch (IOException | InvalidPathException e) {
                   System.err.println("Warning: Error searching for versioned java in " + dirPath + ": " + e.getMessage());
               }

               if (isWindowsOS()) {
                   try {
                       Path dir = Paths.get(dirPath);
                       if (Files.exists(dir)) {
                           try (DirectoryStream<Path> dirStreamExe = Files.newDirectoryStream(dir, "java[0-9]{1,2}.exe")) {
                               for (Path path : dirStreamExe) {
                                   if (!Files.isDirectory(path, LinkOption.NOFOLLOW_LINKS) && Files.isExecutable(path)) {
                                       System.out.println("Found versioned Java exe at: " + path);
                                       return path.toString();
                                   }
                               }
                           }
                       }
                   } catch (IOException | InvalidPathException e) {
                       System.err.println("Warning: Error searching for versioned java.exe in " + dirPath + ": " + e.getMessage());
                   }
               }
           }
           System.err.println("Error: Java executable not found in search paths.");
           return null;
       }
   }
}