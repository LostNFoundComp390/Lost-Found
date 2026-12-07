package com.lostandfound.controller;

import com.lostandfound.exception.AppException;
import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.ValidationException;
import com.lostandfound.model.Claim;
import com.lostandfound.model.Post;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.services.ClaimService;
import com.lostandfound.services.PostService;
import com.lostandfound.services.UserService;
import com.lostandfound.ui.AccountSettings;
import com.lostandfound.ui.BrowseListings;
import com.lostandfound.ui.LoginUI;
import com.lostandfound.ui.ViewClaimants;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

public class ControllerFrame extends JFrame {
    private final Font myFont = new Font("Tahoma", Font.PLAIN, 20);
    public final String login = "LOGIN";
    public final String browsing = "BROWSING";
    public final String settings = "ACCOUNT SETTINGS";
    private final ClaimService claimService;
    private final PostService postService;
    private CardLayout cardLayout;
    private JPanel mainPanel;
    private BrowseListings browsingPanel;
    private LoginUI loginPanel;
    private AccountSettings accountSettingsPanel;


    public ControllerFrame(UserService userService, PostService postService, ClaimService claimService) {
        // Initialization
        cardLayout = new CardLayout();
        mainPanel = new JPanel((cardLayout));
        this.claimService = claimService;
        this.postService = postService;

        setTitle("Lost-Found");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(500, 500));

        // Passing this instance of the controller frame to the login class so they may talk to each other
        // This initializes an instance of the login screen
        loginPanel = new LoginUI(this, userService);
        browsingPanel = new BrowseListings(this, userService, postService);
        accountSettingsPanel = new AccountSettings(this, userService);

        // Add enter key support
        getRootPane().setDefaultButton(loginPanel.getLoginButton());

        // Add our cards to the controller
        mainPanel.add(loginPanel, login);
        mainPanel.add(browsingPanel, browsing);
        mainPanel.add(accountSettingsPanel, settings);
        // put the container into the frame
        setContentPane(mainPanel);

        // start on the login screen
        showLogin();

        // show everything :)!!!!
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void showLogin() {
        // clear the user
        UserSession.getInstance().logout();
        // log out
        cardLayout.show(mainPanel, login);
        // fills the screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public void showBrowsing() {
        browsingPanel.updateAdminVisibility();
        browsingPanel.loadPosts();

        // Show the screen
        cardLayout.show(mainPanel, browsing);

        // fills the screen
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    public void showAccountSettings() {
        accountSettingsPanel.refresh();
        cardLayout.show(mainPanel, settings);

        setExtendedState(JFrame.NORMAL);

        // Force size after the card is shown
        SwingUtilities.invokeLater(() -> {
            setSize(900, 650);
            setPreferredSize(new Dimension(900, 650));
            validate();
            repaint();
            setLocationRelativeTo(null);
        });
    }
    public boolean claimButton(Post post) {
        User currentUser = UserSession.getInstance().getCurrentUser();

        if (currentUser == null) {
            throw new AuthorizationException("You MUST be logged in to perform this action!");
        }

        if (currentUser.isAdmin()) {
            List<Claim> claims = claimService.getClaims(post);

            if (claims.isEmpty()) {
                JOptionPane.showMessageDialog(this, "There are no claims to view!");
                return false;
            }

            ViewClaimants viewer = new ViewClaimants(post, claimService);
            viewer.showAdmin();
            return false;
        } else {
            boolean created = claimService.submitClaim(currentUser, post);
            JOptionPane.showMessageDialog(
                this,
                created ? "Claim submitted!" : "You have already submitted a claim!"
            );

            // postComp needs a boolean to disable the button after a claim was submitted
            return true;
        }
    }

    /**
     * Can only modify post if the owner id is the same as the user id, or user is an admin
     */
    public boolean canModifyPost(Post post) {
        User user = UserSession.getInstance().getCurrentUser();
        if (user == null || post == null) {
            return false;
        }
        return user.getUserID() == post.getOwnerID() || user.isAdmin();
    }

    /**
     * Reusable UI component for selecting an image file and displaying a thumbnail preview.
     *
     * @param existingPhotoPath Existing filename (for Edit Post) or null (for Create Post)
     * @param buttonLabel       Button text (e.g., "Select Image..." or "Change Image...")
     * @param selectedFileOut   Single-element File array that receives the chosen File
     * @return JPanel containing the thumbnail preview, filename field, and browse button
     */
    public JPanel buildImagePickerPanel(String existingPhotoPath, String buttonLabel, final File[] selectedFileOut) {
        JTextField photoField = new JTextField(existingPhotoPath != null ? existingPhotoPath : "", 14);
        photoField.setEditable(false);

        JButton browseImageBtn = new JButton(buttonLabel);
        JLabel imagePreview = new JLabel();
        imagePreview.setPreferredSize(new Dimension(80, 80));
        imagePreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        imagePreview.setHorizontalAlignment(SwingConstants.CENTER);

        // Load current image thumbnail if one already exists
        if (existingPhotoPath != null && !existingPhotoPath.trim().isEmpty()) {
            String firstPhoto = existingPhotoPath.split(",")[0].trim();
            File existingFile = new File("images/" + firstPhoto);
            if (existingFile.exists()) {
                Image scaled = new ImageIcon(existingFile.getAbsolutePath())
                        .getImage()
                        .getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                imagePreview.setIcon(new ImageIcon(scaled));
            }
        }

        browseImageBtn.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Item Image");
            chooser.setFileFilter(new FileNameExtensionFilter("Image Files (JPG, PNG, GIF)", "jpg", "jpeg", "png", "gif"));

            if (chooser.showOpenDialog(browseImageBtn) == JFileChooser.APPROVE_OPTION) {
                selectedFileOut[0] = chooser.getSelectedFile();
                photoField.setText(selectedFileOut[0].getName());

                Image scaled = new ImageIcon(selectedFileOut[0].getAbsolutePath())
                        .getImage()
                        .getScaledInstance(80, 80, Image.SCALE_SMOOTH);
                imagePreview.setIcon(new ImageIcon(scaled));
            }
        });

        JPanel photoControlPanel = new JPanel(new BorderLayout(5, 5));
        photoControlPanel.add(photoField, BorderLayout.CENTER);
        photoControlPanel.add(browseImageBtn, BorderLayout.EAST);

        JPanel photoWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        photoWrapper.add(imagePreview);
        photoWrapper.add(photoControlPanel);

        return photoWrapper;
    }

    /**
     * Copies a newly selected image into the local "images/" folder with a unique timestamp prefix.
     *
     * @param selectedFile  The File chosen by the user (null if no new file was picked)
     * @param fallbackPhoto Existing photo filename to retain if selectedFile is null (or null for new posts)
     * @return The saved unique filename, or fallbackPhoto if no new file was selected
     */
    public String savePostImage(File selectedFile, String fallbackPhoto) {
        if (selectedFile == null) {
            return fallbackPhoto;
        }

        File imagesDir = new File("images");
        if (!imagesDir.exists()) {
            imagesDir.mkdirs();
        }

        String uniqueFileName = System.currentTimeMillis() + "_" + selectedFile.getName();
        Path destination = Paths.get(imagesDir.getAbsolutePath(), uniqueFileName);
        try {
            Files.copy(selectedFile.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ex) {
            throw new AppException("Failed to save new image: " + ex.getMessage(), ex);
        }

        return uniqueFileName;
    }

    public void editPost(Post post) {
        if (UserSession.getInstance().getCurrentUser() == null) {
            throw new AuthorizationException("You MUST be logged in to perform this action!");
        }
        if (!canModifyPost(post)) {
            throw new AuthorizationException("You can only edit your own posts.");
        }

        // Pre-filled form fields
        JTextField nameField = new JTextField(post.getName(), 20);
        String[] categories = {"Accessories", "Electronics", "Clothing", "Bags", "Misc"};
        JComboBox<String> categoryBox = new JComboBox<>(categories);
        categoryBox.setSelectedItem(post.getCategory());

        JTextField locationField = new JTextField(post.getLocation(), 20);
        JTextField expirationField = new JTextField(post.getStringExpiration(), 20);
        JTextField valueStatusField = new JTextField(post.getValueStatus() != null ? post.getValueStatus() : "Standard", 20);

        JTextArea descArea = new JTextArea(post.getDesc(), 2, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);

        final File[] selectedImageFile = {null};
        JPanel photoWrapper = buildImagePickerPanel(post.getPhoto(), "Change Image...", selectedImageFile);

        // Layout the dialog form
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        formPanel.add(new JLabel("Item Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Category:"));
        formPanel.add(categoryBox);
        formPanel.add(new JLabel("Location:"));
        formPanel.add(locationField);
        formPanel.add(new JLabel("Expiration Date (YYYY-MM-DD):"));
        formPanel.add(expirationField);
        formPanel.add(new JLabel("Item Image:"));
        formPanel.add(photoWrapper);
        formPanel.add(new JLabel("Value Status:"));
        formPanel.add(valueStatusField);
        formPanel.add(new JLabel("Description:"));
        formPanel.add(descScroll);

        applyFont(formPanel);

        JDialog dialog = new JDialog(this, "Edit Post", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setLayout(new BorderLayout(10, 10));

        JButton saveButton = new JButton("Save Changes");
        JButton cancelButton = new JButton("Cancel");

        saveButton.addActionListener(e -> {
            String newName = nameField.getText().trim();
            String newDesc = descArea.getText().trim();
            String newLocation = locationField.getText().trim();
            String newExp = expirationField.getText().trim();

            if (newName.isEmpty() || newDesc.isEmpty() || newLocation.isEmpty() || newExp.isEmpty()) {
                throw new ValidationException("Name, location, expiration date, and description cannot be empty.");
            }

            String finalPhotoName = savePostImage(selectedImageFile[0], post.getPhoto());

            // Update the Post object in memory
            post.setName(newName);
            post.setCategory((String) categoryBox.getSelectedItem());
            post.setLocation(newLocation);
            post.setExpirationDate(newExp);
            post.setPhoto(finalPhotoName);
            post.setValueStatus(valueStatusField.getText().trim());
            post.setDesc(newDesc);

            // Persist to SQLite and refresh UI
            postService.updatePost(post);
            browsingPanel.refreshPosts();
            dialog.dispose();
            JOptionPane.showMessageDialog(this, "Post updated!");
        });

        cancelButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        applyFont(buttonPanel);

        dialog.add(formPanel, BorderLayout.CENTER);
        dialog.add(buttonPanel, BorderLayout.SOUTH);
        dialog.getRootPane().setDefaultButton(saveButton);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    public void deletePost(Post post) {
        if (UserSession.getInstance().getCurrentUser() == null) {
            throw new AuthorizationException("You MUST be logged in to perform this action!");
        }
        if (!canModifyPost(post)) {
            throw new AuthorizationException("You can only delete your own posts.");
        }

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete \"" + post.getName() + "\"?",
            "Delete Post",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            postService.deletePost(post.getProductID());
            browsingPanel.removePost(post);
            JOptionPane.showMessageDialog(this, "Post deleted!");
        }
    }

    // Credit: Nina — restores a soft-deleted post back to its active/original view
    public void restorePost(Post post) {
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new AuthorizationException("You MUST be logged in to perform this action!");
        }
        if (!currentUser.isAdmin()) {
            throw new AuthorizationException("Only admins can restore deleted posts.");
        }
        if (post == null) {
            throw new ValidationException("Post cannot be null.");
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to restore \"" + post.getName() + "\"?",
                "Restore Post",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            postService.restorePost(post.getProductID());
            post.setDeleted(false);
            browsingPanel.refreshPosts();
            JOptionPane.showMessageDialog(this, "Post restored!");
        }
    }

    public void createNewPost() {
        // init components
        DateTimeFormatter datePattern = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String postedDate = LocalDate.now(ZoneId.of("America/New_York")).format(datePattern);
        User currentUser = UserSession.getInstance().getCurrentUser();
        if (currentUser == null) {
            throw new AuthorizationException("You MUST be logged in to create a post!");
        }
        int ownerID = currentUser.getUserID();
        String status = "unclaimed";

        JTextField nameField = new JTextField();
        JTextField locationField = new JTextField();
        JTextField expirationField = new JTextField();
        JTextField valueStatusField = new JTextField();

        String[] categories = {"Accessories", "Electronics", "Clothing", "Bags", "Misc"};
        JComboBox<String> categoryBox = new JComboBox<>(categories);

        String[] validLocations = {"DMF", "Crimson", "Crim", "Hunt", "RSU", "Library", "Misc", "Max", "Maxwell"};
        boolean hasValidLocation = false;

        JTextArea descArea = new JTextArea();
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane descScroll = new JScrollPane(descArea);

        final File[] selectedImageFile = {null};
        JPanel photoWrapper = buildImagePickerPanel(null, "Select Image...", selectedImageFile);

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        formPanel.add(new JLabel("Item name: "));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Category: "));
        formPanel.add(categoryBox);
        formPanel.add(new JLabel("Location: "));
        formPanel.add(locationField);
        formPanel.add(new JLabel("Expiration Date (YYYY-MM-DD): "));
        formPanel.add(expirationField);
        formPanel.add(new JLabel("Image: "));
        formPanel.add(photoWrapper);
        formPanel.add(new JLabel("Value Status: "));
        formPanel.add(valueStatusField);
        formPanel.add(new JLabel("Description: "));
        formPanel.add(descScroll);

        applyFont(formPanel);

        while (true) {
            int result = JOptionPane.showConfirmDialog(this,
                    formPanel,
                    "Create Post",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE);

            if (result != JOptionPane.OK_OPTION) {
                return;
            }

            String valueStatus = valueStatusField.getText().trim();
            String category = Objects.requireNonNull(categoryBox.getSelectedItem()).toString();
            String name = nameField.getText().trim();
            String desc = descArea.getText().trim();
            String location = locationField.getText().trim();
            String testLocation = location.toLowerCase();
            String expiration = expirationField.getText().trim();

            for (String loc : validLocations) {
                if (testLocation.contains(loc.toLowerCase())) {
                    hasValidLocation = true;
                    break;
                }
            }

            if (!hasValidLocation) {
                JOptionPane.showMessageDialog(this, "Location must mention a campus building! \n" +
                        "(e.g DMF, RSU, Crim, Maxwell, Hunt Hall, or misc)");
                continue;
            }

            if (name.isEmpty() || desc.isEmpty() || location.isEmpty() || expiration.isEmpty() || category.isEmpty() || valueStatus.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Fields cannot be empty!");
                continue;
            }

            if (selectedImageFile[0] == null) {
                JOptionPane.showMessageDialog(this, "Please select an image to represent this item.");
                continue;
            }

            String finalPhotoName = savePostImage(selectedImageFile[0], null);

            Post post = new Post(status, postedDate, desc, category, name, expiration, ownerID, finalPhotoName, valueStatus, location);
            postService.createPost(post);
            browsingPanel.refreshPosts();
            JOptionPane.showMessageDialog(this, "Post Created!");
            break;
        }
    }

    private void applyFont(Component c) {
        c.setFont(myFont);
        if (c instanceof Container cont) {
            for (Component child : cont.getComponents()) applyFont(child);
        }
    }
}
