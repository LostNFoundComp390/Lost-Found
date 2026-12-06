package com.lostandfound.ui;

import com.lostandfound.controller.ControllerFrame;
import com.lostandfound.model.Post;
import com.lostandfound.model.User;

import javax.swing.*;
import java.awt.*;

public class PostComponent extends JPanel {
    // Main components
    private final int previewLength = 30;
    private Font myFont = new Font("Tahoma", Font.PLAIN, 15);
    private Post post;
    private final JTextArea descriptionArea = new JTextArea();
    private final JButton more = new JButton("More...");
    private final JButton claim = new JButton("Yours?");
    private final JButton edit = new JButton("Edit");
    private final JButton delete = new JButton("Delete");
    private final Color deletedBadgeColor = new Color(185, 28, 28);
    private final Color claimedBadgeColor = new Color(37, 99, 235);
    private final Color expiredBadgeColor = new Color(180, 83, 9);
    private final Color activeBadgeColor = new Color(21, 128, 61);
    private final JLabel ownerLabel = new JLabel();
    private final JLabel statusBadge = new JLabel();
    private String description;
    private boolean expanded = false;

    private User user;
    private ControllerFrame control;

    public PostComponent(Post post, ControllerFrame controller){
        this.post = post;
        this.description = post.getDesc();
        this.control = controller;

        buildComponent();
    }

    private void buildComponent(){
        JLabel nameLabel = new JLabel(post.getName());
        JLabel locationLabel = new JLabel(post.getLocation());
        JLabel categoryLabel = new JLabel(post.getCategory());
        JLabel postedDate = new JLabel(("Found: " + post.getPostedString()));
        JLabel expirationDate = new JLabel(("Expires: " + post.getStringExpiration()));

        JPanel descriptionContainer = new JPanel(new GridBagLayout());
        JPanel headerContainer = new JPanel(new GridBagLayout());
        JPanel buttonsContainer = new JPanel(new GridBagLayout());
        JPanel secondHeader = new JPanel(new GridBagLayout());

        setLayout(new GridBagLayout());

        // A compound border allows us to make an outline around the post card and add padding
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.BLACK),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)));

        // Container for images
        JPanel imagePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        imagePanel.setOpaque(false);

        String photoPath = post.getPhoto();
        if (photoPath != null && !photoPath.trim().isEmpty()) {
            // Split by comma to get each image filename
            String[] photos = photoPath.split(",");

            for (String photo : photos) {
                String cleanFileName = photo.trim();
                java.io.File imgFile = new java.io.File("images/" + cleanFileName);

                if (imgFile.exists()) {
                    ImageIcon originalIcon = new ImageIcon(imgFile.getAbsolutePath());
                    Image scaledImg = originalIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);

                    JLabel imgLabel = new JLabel(new ImageIcon(scaledImg));
                    imagePanel.add(imgLabel);
                }
            }
        }
        // change appearance based on user role
        setClaimButton();

        // prep the header container
        secondHeader.add(categoryLabel, constraints(0, 0, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        secondHeader.add(locationLabel, constraints(1, 0, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        secondHeader.add(ownerLabel, constraints(0, 1, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        secondHeader.add(statusBadge, constraints(1, 1, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));

        ownerLabel.setFont(myFont);
        ownerLabel.setVisible(false);
        statusBadge.setFont(myFont.deriveFont(Font.BOLD, 13f));
        statusBadge.setOpaque(true);
        statusBadge.setForeground(Color.WHITE);
        statusBadge.setBorder(BorderFactory.createEmptyBorder(2, 6, 2, 6));
        statusBadge.setVisible(false);

        // prep the buttons container
        // claim MUST come first because some components wont have a more..
        buttonsContainer.add(claim, constraints(0, 0, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        buttonsContainer.add(more, constraints(1, 0, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        buttonsContainer.add(edit, constraints(0, 1, 1, 1, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        buttonsContainer.add(delete, constraints(1, 1, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        delete.setFont(myFont);
        // Credit: Nina — deleted posts swap Delete for Restore
        if (this.post.isDeleted()) {
            delete.setText("Restore");
            delete.addActionListener(event -> openRestore());
        } else {
            delete.setText("Delete");
            delete.addActionListener(event -> openDelete());
        }
        delete.setVisible(control != null && control.canModifyPost(this.post));

        // contain the description and the button
        // Put the button below the description
        descriptionContainer.add(descriptionArea, constraints(0, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        descriptionContainer.add(buttonsContainer, constraints(0, 2, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));

        // contain the object name and the category next to each other
        headerContainer.add(nameLabel, constraints(0, 0, 2, 0, GridBagConstraints.NONE, GridBagConstraints.CENTER));
        headerContainer.add(postedDate, constraints(0, 1, 1, 1, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        headerContainer.add(expirationDate, constraints(1, 1, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));

        // The description area setup
        descriptionArea.setEditable(false);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setOpaque(false);
        descriptionArea.setBorder(BorderFactory.createEmptyBorder());
        descriptionArea.setColumns(16);
        descriptionArea.setText(shorten(description, previewLength));

        // assign fonts
        categoryLabel.setFont(myFont);
        nameLabel.setFont(myFont.deriveFont(Font.BOLD, 20f));
        locationLabel.setFont(myFont);
        descriptionArea.setFont(myFont);
        more.setFont(myFont);
        claim.setFont(myFont);
        edit.setFont(myFont);
        delete.setFont(myFont);
        edit.addActionListener(event -> openEdit());
        edit.setVisible(!post.isDeleted() && control != null && control.canModifyPost(this.post));
        expirationDate.setFont(myFont);
        postedDate.setFont(myFont);

        // assign a listener to the more button
        more.addActionListener(event -> toggleDesc());

        // assign a listener to the claim button
        claim.addActionListener(event -> toggleClaim());

        if (description.length() <= previewLength) {
            more.setText(" ");
            more.setEnabled(false);
            more.setBorderPainted(false);
            more.setContentAreaFilled(false);
        }

        // Add the first header
        add(headerContainer,
                constraints(0, 0, 3, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.CENTER));
        // Add the second header
        add(secondHeader,
                constraints(0, 1, 3, 1, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        // Add the image panel
        add(imagePanel,
                constraints(0, 2, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_START));
        // Add the description
        add(descriptionContainer,
                constraints(1, 2, 1, 1, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_END));
    }

    // Helper method stolen from another one of my projects
    private String shorten(String text, int maxLength){
        if (text.length() <= maxLength) {
            return text;
        }
        return text.substring(0, maxLength) + "...";
    }

    private GridBagConstraints constraints(
            int column,
            int row,
            int width,
            float weightx,
            int fill,
            int anchor
    ) {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = column;
        gbc.gridy = row;
        gbc.gridwidth = width;
        gbc.fill = fill;
        gbc.weightx = weightx;
        gbc.anchor = anchor;

        return gbc;
    }

    private void toggleDesc(){
        setExpanded(!expanded);
    }

    private void toggleClaim(){
        if (control != null && control.claimButton(this.post)) {
            claim.setText("Requested!");
            claim.setEnabled(false);
        }
    }

    private void openEdit(){
        if (control != null) {
            control.editPost(this.post);
        }
    }

    private void openDelete() {
        if (control != null) {
            control.deletePost(this.post);
        }
    }

    // Credit: Nina
    private void openRestore() {
        if (control != null) {
            control.restorePost(this.post);
        }
    }

    public void setExpanded(Boolean expanded){
        this.expanded = expanded;

        if (expanded) {
            descriptionArea.setText(description);
            more.setText("Less...");
        } else {
            descriptionArea.setText(shorten(description, previewLength));
            more.setText("More...");
        }

        revalidate();
        repaint();
    }

    // Test display
    public static void test(){
        Post testPost = Post.of(
                "Unclaimed",
                "2026-09-28",
                "Black Hydroflask with a silver lid and a small dent near the bottom.",
                "Accessories",
                "Water Bottle",
                "2026-10-28",
                1,
                "hydroflask.jpg",
                "Standard",
                "DMF"
        );
        JFrame frame = new JFrame("Post Component Test");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel container = new JPanel(new BorderLayout());
        container.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        container.add(new PostComponent(testPost, null), BorderLayout.CENTER);

        frame.setContentPane(container);
        frame.setSize(600, 350);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    public void setUser(User user){
        this.user = user;
        boolean deleted = post.isDeleted();
        claim.setEnabled(!deleted);
        edit.setVisible(!deleted && control != null && control.canModifyPost(this.post));
        refreshAdminInfo();
    }

    // show owner and status tag for admins across all tabs
    private void refreshAdminInfo(){
        boolean isAdmin = (this.user != null && this.user.isAdmin());
        ownerLabel.setVisible(isAdmin);
        statusBadge.setVisible(isAdmin);

        if (isAdmin) {
            String ownerName = (post.getOwnerUsername() != null && !post.getOwnerUsername().isBlank())
                    ? post.getOwnerUsername()
                    : "User #" + post.getOwnerID();
            ownerLabel.setText("Owner: " + ownerName);

            if (post.isDeleted()) {
                statusBadge.setText("DELETED");
                statusBadge.setBackground(deletedBadgeColor);
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(deletedBadgeColor, 2),
                        BorderFactory.createEmptyBorder(10, 10, 10, 10)));
            } else if ("claimed".equalsIgnoreCase(post.getStatus())) {
                statusBadge.setText("CLAIMED");
                statusBadge.setBackground(claimedBadgeColor);
            } else if (post.isExpired()) {
                statusBadge.setText("EXPIRED");
                statusBadge.setBackground(expiredBadgeColor);
            } else {
                statusBadge.setText("ACTIVE");
                statusBadge.setBackground(activeBadgeColor);
            }
        }

        if (post.isDeleted()) {
            claim.setVisible(false);
            edit.setVisible(false);
            // Credit: Nina — show Restore button only for admins on deleted posts
            delete.setVisible(isAdmin);
        } else {
            delete.setVisible(control != null && control.canModifyPost(this.post));
        }
    }

    // change button
    public void setClaimButton(){
        if (this.user == null) {
            return;
        }

        if (this.user.isAdmin()) {
            this.claim.setText("View Claimants");
        } else {
            this.claim.setText("Yours?");
        }

        this.revalidate();
        this.repaint();
    }

    // show or hide the claim button depending on which tab displays this card
    public void setClaimVisible(boolean visible){
        this.claim.setVisible(visible);
        this.revalidate();
        this.repaint();
    }

    // Test main
    public static void main(String[] args) {
        SwingUtilities.invokeLater(PostComponent::test);
    }
}
