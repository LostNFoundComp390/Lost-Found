package com.lostandfound.ui;
// Comp 390
// Browse listings page where users can browse their lost and found items

import com.formdev.flatlaf.FlatClientProperties;
import com.lostandfound.controller.ControllerFrame;
import com.lostandfound.model.Post;
import com.lostandfound.model.User;
import com.lostandfound.model.UserSession;
import com.lostandfound.services.PostService;
import com.lostandfound.services.UserService;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class BrowseListings extends JPanel {
    private static final String[] CATEGORY_OPTIONS = {
        "All Categories", "Accessories", "Electronics", "Clothing", "Bags", "Misc"
    };
    private static final String[] LOCATION_OPTIONS = {
        "All Locations", "DMF", "RSU", "Hunt Hall", "Crimson Hall", "Maxwell Library", "Burnell Hall", "Misc"
    };

    private static final int ACTIVE_TAB = 0;
    private static final int EXPIRED_TAB = 1;
    private static final int ALL_TAB = 2;

    private final ControllerFrame controls;
    private List<Post> allPosts;

    private final JPanel categoryPanel;
    private final JPanel searchPanel;
    private final JPanel listModel;
    private final JPanel listingsPanel;
    private final JPanel headerPanel;
    private final JPanel footerPanel;
    private final JPanel addPostPanel;

    private final Font myFont = new Font("Tahoma", Font.PLAIN, 20);
    private final Color policeBannerBg = new Color(180, 83, 9);
    private final Color policeBannerFg = Color.WHITE;
    private final Color fallbackBlue = new Color(37, 99, 235);

    private final JScrollPane scrollPane;
    private final JTabbedPane tabbedPane;
    private final JPanel expiredListingsPanel;
    private final JScrollPane expiredScrollPane;
    private final JPanel expiredTabPanel;
    private final JLabel policeNoticeLabel;
    private final JPanel allListingsPanel;
    private final JScrollPane allScrollPane;

    private final JButton logoutButton;
    private final JButton resetButton;
    private final JButton createPostButton;
    private final JButton searchButton;
<<<<<<< feat/create-accounts
    private final JButton accountSettings;

    private final JButton dmfButton;
    private final JButton rsuButton;
    private final JButton huntButton;
    private final JButton crimButton;
    private final JButton maxwellButton;
    private final JButton burnellButton;
    private final JButton miscButton;
=======
    private final JComboBox<String> categoryBox;
    private final JComboBox<String> locationBox;
>>>>>>> main
    private final JTextField searchField;
    private final JLabel searchLabel;

    // Credit: Nina — admin-only status filter buttons moved to left sidebar
    private final JPanel adminStatusPanel;
    private final JButton allTabButton;
    private final JButton unclaimedTabButton;
    private final JButton claimedTabButton;
    private final JButton expiredTabButton;
    private final JButton deletedTabButton;

    private final PostService postService;
    private final UserService userService;
    private User user;
    private List<PostComponent> postComps;

    private String currentCategory;
    private String currentKeyword;
    private String currentLocation;
    private String currentStatusFilter = "ALL";
    private boolean resettingFilters = false;

    // Turning BrowseListings into a panel to work with controller Frame
    public BrowseListings(ControllerFrame controller, UserService userService, PostService postService) {
        // Set up of main panel
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        this.currentCategory = null;
        this.currentKeyword = null;
        this.currentLocation = null;

        this.controls = controller;
        this.postService = postService;
        this.userService = userService;
        this.postComps = new ArrayList<>();

        headerPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel = new JPanel(new BorderLayout(5, 0));
        categoryPanel = new JPanel(new GridBagLayout());
        listingsPanel = new JPanel(new GridLayout(0, 3, 10, 10)); // allows dynamic sizing with auto sorting, 3 across and infinite down
        listModel = new JPanel(new GridBagLayout());
        scrollPane = new JScrollPane(listingsPanel);
        footerPanel = new JPanel(new GridBagLayout());

        // Search bar
        searchField = new JTextField();
        searchLabel = new JLabel("Search: ");
        JLabel categories = new JLabel("Category");
        JLabel locations = new JLabel("Location");

        addPostPanel = new JPanel(new GridBagLayout());
        createPostButton = new JButton("+");
<<<<<<< feat/create-accounts
        accountSettings = new JButton("Account Settings");

=======
>>>>>>> main
        searchButton = new JButton("Search");
        resetButton = new JButton("Reset");
        logoutButton = new JButton("Log Out");

        // category and location dropdown filters
        categoryBox = new JComboBox<>(CATEGORY_OPTIONS);
        locationBox = new JComboBox<>(LOCATION_OPTIONS);

        // Credit: Nina — admin-only status filter buttons in the left sidebar
        adminStatusPanel = new JPanel(new GridLayout(0, 1, 0, 6));
        JLabel statusLabel = new JLabel("Status Filter");
        allTabButton = new JButton("All Posts");
        unclaimedTabButton = new JButton("Unclaimed");
        claimedTabButton = new JButton("Claimed");
        expiredTabButton = new JButton("Expired");
        deletedTabButton = new JButton("Deleted");

        adminStatusPanel.add(statusLabel);
        adminStatusPanel.add(allTabButton);
        adminStatusPanel.add(unclaimedTabButton);
        adminStatusPanel.add(claimedTabButton);
        adminStatusPanel.add(expiredTabButton);
        adminStatusPanel.add(deletedTabButton);

        allTabButton.addActionListener(e -> selectStatusTab("ALL"));
        unclaimedTabButton.addActionListener(e -> selectStatusTab("UNCLAIMED"));
        claimedTabButton.addActionListener(e -> selectStatusTab("CLAIMED"));
        expiredTabButton.addActionListener(e -> selectStatusTab("EXPIRED"));
        deletedTabButton.addActionListener(e -> selectStatusTab("DELETED"));

        // Add dropdown filters and admin status section to left sidebar
        listModel.add(categories, constraints(0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        listModel.add(categoryBox, constraints(0, 1, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        listModel.add(locations, constraints(0, 2, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        listModel.add(locationBox, constraints(0, 3, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        listModel.add(resetButton, constraints(0, 4, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));
        listModel.add(adminStatusPanel, constraints(0, 5, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.LINE_START));

        // Action listeners
        logoutButton.addActionListener(event -> {
            UserSession.getInstance().logout();
            controls.showLogin();
        });

        categoryBox.addActionListener(event -> {
            if (!resettingFilters) {
                currentCategory = getSelectedCategoryFilter();
                makeSearch();
            }
        });

        locationBox.addActionListener(event -> {
            if (!resettingFilters) {
                currentLocation = getSelectedLocationFilter();
                makeSearch();
            }
        });

<<<<<<< feat/create-accounts
        accountSettings.addActionListener(event -> {
            controls.showAccountSettings();
        });

        // Set up of right most button
        addPostPanel.setOpaque(false);
        addPostPanel.add(createPostButton, constraints(0,0,1,1,0, GridBagConstraints.NONE, GridBagConstraints.EAST));
        addPostPanel.add(accountSettings, constraints(1,0,1,1,0, GridBagConstraints.NONE, GridBagConstraints.EAST));
=======
        resetButton.addActionListener(event -> resetFilters());
        searchField.addActionListener(event -> makeSearch());
        searchButton.addActionListener(event -> makeSearch());
        createPostButton.addActionListener(event -> newPost());

        // Set up of right most button
        addPostPanel.setOpaque(false);
        addPostPanel.add(createPostButton, constraints(0, 0, 1, 1, 0, GridBagConstraints.NONE, GridBagConstraints.EAST));
>>>>>>> main

        searchPanel.add(searchLabel, BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);
        headerPanel.add(searchPanel, BorderLayout.CENTER);
        headerPanel.add(addPostPanel, BorderLayout.EAST);

        // Fix the cooked scrolling
        scrollPane.getVerticalScrollBar().setUnitIncrement(25);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(25);

        // recently expired tab (BSU police custody)
        expiredListingsPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        expiredScrollPane = new JScrollPane(expiredListingsPanel);
        expiredScrollPane.getVerticalScrollBar().setUnitIncrement(25);
        expiredScrollPane.getHorizontalScrollBar().setUnitIncrement(25);

        policeNoticeLabel = new JLabel(
                "Notice: These items expired within the past month and are now in BSU Police custody. Please contact BSU Police to inquire.",
                SwingConstants.CENTER
        );
        policeNoticeLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        policeNoticeLabel.setOpaque(true);
        policeNoticeLabel.setBackground(policeBannerBg);
        policeNoticeLabel.setForeground(policeBannerFg);

        expiredTabPanel = new JPanel(new BorderLayout(0, 8));
        expiredTabPanel.add(policeNoticeLabel, BorderLayout.NORTH);
        expiredTabPanel.add(expiredScrollPane, BorderLayout.CENTER);

        // admin All tab (shown dynamically in updateAdminVisibility)
        allListingsPanel = new JPanel(new GridLayout(0, 3, 10, 10));
        allScrollPane = new JScrollPane(allListingsPanel);
        allScrollPane.getVerticalScrollBar().setUnitIncrement(25);
        allScrollPane.getHorizontalScrollBar().setUnitIncrement(25);

        // center tabbed view for active, recently expired, and admin-all listings
        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Current Listings", scrollPane);
        tabbedPane.addTab("Recently Expired", expiredTabPanel);
        tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, FlatClientProperties.TABBED_PANE_TAB_TYPE_CARD);
        tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_HAS_FULL_BORDER, true);
        tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_SHOW_TAB_SEPARATORS, true);

        // refresh only when user switches tabs while panel is visible
        tabbedPane.addChangeListener(event -> {
            if (tabbedPane.isShowing()) {
                makeSearch();
            }
        });

        // add logout to the footerPanel
        footerPanel.add(logoutButton, constraints(0, 0, 1, 1, 0, GridBagConstraints.NONE, GridBagConstraints.LINE_END));
        categoryPanel.add(listModel);

        // Row 0: Header
        add(headerPanel, constraints(0, 0, 3, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.NORTH));

        // Row 1 Left: Sidebar (dropdowns + admin-only status buttons)
        add(categoryPanel, constraints(0, 1, 1, 0, 0, GridBagConstraints.NONE, GridBagConstraints.NORTHWEST));

        // Row 1 Center: Tabbed listings view
        add(tabbedPane, constraints(1, 1, 2, 1, 1, GridBagConstraints.BOTH, GridBagConstraints.CENTER));

        // Row 2 Bottom: Footer
        add(footerPanel, constraints(0, 2, 3, 1, 0, GridBagConstraints.BOTH, GridBagConstraints.SOUTH));

        // Fonts
        logoutButton.setFont(myFont);
        logoutButton.setFont(myFont.deriveFont(Font.BOLD));
        tabbedPane.setFont(myFont);
        policeNoticeLabel.setFont(myFont.deriveFont(Font.BOLD, 16f));
    }

    private String getSelectedCategoryFilter() {
        String selected = (String) categoryBox.getSelectedItem();
        if (selected == null || "All Categories".equals(selected)) {
            return null;
        }
        return selected;
    }

    private String getSelectedLocationFilter() {
        String selected = (String) locationBox.getSelectedItem();
        if (selected == null || "All Locations".equals(selected)) {
            return null;
        }
        return switch (selected) {
            case "Hunt Hall" -> "Hunt";
            case "Crimson Hall" -> "Crimson";
            case "Maxwell Library" -> "Maxwell";
            case "Burnell Hall" -> "Burnell";
            default -> selected;
        };
    }

    // Credit: Nina — status filter selection for admin left sidebar
    private void selectStatusTab(String statusFilter) {
        this.currentStatusFilter = statusFilter;
        updateFilterButtonStyles();

        // automatically jump to the Admin "All" tab when picking a status filter
        if (tabbedPane.getTabCount() > ALL_TAB && tabbedPane.getSelectedIndex() != ALL_TAB) {
            tabbedPane.setSelectedIndex(ALL_TAB);
        } else {
            makeSearch();
        }
    }

    private void resetFilters() {
        resettingFilters = true;
        currentCategory = null;
        currentLocation = null;
        currentKeyword = null;
        currentStatusFilter = "ALL";
        searchField.setText("");
        categoryBox.setSelectedIndex(0);
        locationBox.setSelectedIndex(0);
        resettingFilters = false;

        updateFilterButtonStyles();
        makeSearch();
    }

    private void makeSearch() {
        currentKeyword = searchField.getText();
        int selectedTab = tabbedPane.getSelectedIndex();

        // filter whichever tab is currently active
        if (selectedTab == EXPIRED_TAB) {
            renderPosts(
                    expiredListingsPanel,
                    postService.searchRecentlyExpiredForUser(currentKeyword, currentCategory, currentLocation),
                    false
            );
        } else if (selectedTab == ALL_TAB) {
            renderPosts(
                    allListingsPanel,
                    postService.searchAllForAdmin(currentKeyword, currentCategory, currentLocation, currentStatusFilter),
                    true
            );
        } else {
            renderPosts(
                    listingsPanel,
                    postService.searchActive(currentKeyword, currentCategory, currentLocation),
                    true
            );
        }
    }

    // Credit: Nina — highlights active admin status button
    private void updateFilterButtonStyles() {
        setButtonActive(allTabButton, "ALL".equalsIgnoreCase(currentStatusFilter));
        setButtonActive(unclaimedTabButton, "UNCLAIMED".equalsIgnoreCase(currentStatusFilter));
        setButtonActive(claimedTabButton, "CLAIMED".equalsIgnoreCase(currentStatusFilter));
        setButtonActive(expiredTabButton, "EXPIRED".equalsIgnoreCase(currentStatusFilter));
        setButtonActive(deletedTabButton, "DELETED".equalsIgnoreCase(currentStatusFilter));
    }

    private void setButtonActive(JButton button, boolean active) {
        if (active) {
            // Use FlatLaf's theme accent color, or fall back to a bright blue on 3rd-party black themes
            Color activeBg = UIManager.getColor("Component.accentColor");
            if (activeBg == null) {
                activeBg = fallbackBlue;
            }

            button.setBackground(activeBg);
            button.setForeground(Color.WHITE);
            button.setFont(myFont.deriveFont(Font.BOLD));
        } else {
            // Restore the FlatLaf dark theme's default button colors
            button.setBackground(UIManager.getColor("Button.background"));
            button.setForeground(UIManager.getColor("Button.foreground"));
            button.setFont(myFont.deriveFont(Font.PLAIN));
        }
    }

    public void setPosts(List<Post> posts) {
        renderPosts(listingsPanel, posts, true);
    }

    // shared renderer for all tabs; allowClaim hides the claim button on expired items
    private void renderPosts(JPanel targetPanel, List<Post> posts, boolean allowClaim) {
        // Initialization
        JLabel emptyLabel = new JLabel("No listings are available");
        emptyLabel.setFont(myFont);

        // Delete everything if there is anything, will be useful later with add/deleting
        targetPanel.removeAll();
        postComps.clear();

        // If there are no posts, provide feedback. Will also be useful later
        if (posts.isEmpty()) {
            emptyLabel.setHorizontalAlignment(SwingConstants.CENTER);
            targetPanel.add(emptyLabel, constraints(0, 0, 1, 1, 0, GridBagConstraints.HORIZONTAL, GridBagConstraints.PAGE_START));
        } else {
            User currentUser = UserSession.getInstance().getCurrentUser();
            for (Post post : posts) {
                PostComponent pc = new PostComponent(post, controls);

                // set the user for the view claimants button
                pc.setUser(currentUser);
                pc.setClaimButton();
                pc.setClaimVisible(allowClaim && !post.isDeleted());

                // add the comp
                postComps.add(pc);
                targetPanel.add(pc);
            }
        }

        // just in case something has been missed along the way
        // we do not want to apply font to the listings panel
        applyFont(headerPanel);
        applyFont(footerPanel);
        applyFont(categoryPanel);
        applyFont(addPostPanel);

        // update page
        targetPanel.revalidate();
        targetPanel.repaint();
    }

    // Helper method stolen from postComponents
    private GridBagConstraints constraints(
            int column,
            int row,
            int width,
            float weightx,
            float weighty,
            int fill,
            int anchor
    ) {
        GridBagConstraints gbc = new GridBagConstraints();
        // Add 5 empty pixels as padding around every component
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = column;
        gbc.gridy = row;
        gbc.gridwidth = width;
        gbc.weightx = weightx; // determines how components share extra space if multiple components can expand into the same space
        gbc.weighty = weighty; // determines how components share extra vertical space
        gbc.fill = fill; // determines if and where a component can expand into extra space
        gbc.anchor = anchor; // determines component alignment within its own cell

        return gbc;
    }

    /**
     * We add the posts only after the user has logged in
     */
    public void loadPosts() {
        resettingFilters = true;
        currentCategory = null;
        currentLocation = null;
        currentKeyword = null;
        currentStatusFilter = "ALL";
        searchField.setText("");
        categoryBox.setSelectedIndex(0);
        locationBox.setSelectedIndex(0);
        resettingFilters = false;

        updateFilterButtonStyles();

        // always start on the active listings tab when entering browse view
        if (tabbedPane.getSelectedIndex() != ACTIVE_TAB) {
            tabbedPane.setSelectedIndex(ACTIVE_TAB);
        }
        this.allPosts = postService.searchActive(null, null, null);
        setPosts(allPosts);
    }

    /**
     * This will handle what component can be seen by an admin
     *
     */
    public void updateAdminVisibility() {
        User user = UserSession.getInstance().getCurrentUser();
        boolean isAdmin = (user != null && user.isAdmin());
<<<<<<< feat/create-accounts
        boolean isLoggedIn = (user != null);

        createPostButton.setVisible(isAdmin);
        accountSettings.setVisible(isLoggedIn);
        addPostPanel.setVisible(isLoggedIn);

        headerPanel.revalidate();
        headerPanel.repaint();
=======
        addPostPanel.setVisible(isAdmin);
        adminStatusPanel.setVisible(isAdmin);

        // show the All tab only for admins
        if (isAdmin && tabbedPane.getTabCount() == 2) {
            tabbedPane.addTab("All", allScrollPane);
        } else if (!isAdmin && tabbedPane.getTabCount() > 2) {
            if (tabbedPane.getSelectedIndex() == ALL_TAB) {
                tabbedPane.setSelectedIndex(ACTIVE_TAB);
            }
            tabbedPane.removeTabAt(ALL_TAB);
        }

        headerPanel.revalidate();
        headerPanel.repaint();
        categoryPanel.revalidate();
        categoryPanel.repaint();

>>>>>>> main
        this.revalidate();
        this.repaint();
    }

    // todo: update to work with userSession
    public void setUser(User user){
        // assign the current user
        this.user = user;

        // update the little components
        for (PostComponent pc : postComps) {
            pc.setUser(this.user);
            pc.setClaimButton();
        }

        boolean isAdmin = (user != null && user.isAdmin());
        addPostPanel.setVisible(isAdmin);
        adminStatusPanel.setVisible(isAdmin);

        headerPanel.revalidate();
        headerPanel.repaint();

        this.revalidate();
        this.repaint();
    }

    public User getUser(){
        return this.user;
    }

    public void refreshPosts(){
        makeSearch();
    }

    public void removePost(Post post) {
        if (allPosts != null) {
            allPosts.remove(post);
        }
        makeSearch();
    }

    public void newPost(){
        controls.createNewPost();
    }

    private void applyFont(Component c) {
        c.setFont(myFont);
        if (c instanceof Container cont) {
            for (Component child : cont.getComponents()) applyFont(child);
        }
    }
}
