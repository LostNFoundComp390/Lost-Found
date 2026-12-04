package com.lostandfound.ui;

import com.lostandfound.controller.ControllerFrame;
import com.lostandfound.exception.AppException;
import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.DataAccessException;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;

/**
 * Global Swing {@link EventQueue} wrapper that acts as a safety net for uncaught
 * runtime exceptions thrown on the Event Dispatch Thread (EDT), so UI views do not
 * need {@code try-catch} blocks.
 *
 * <h2>Setup</h2>
 * <p>Install once at startup before {@code SwingUtilities.invokeLater(...)}:</p>
 * <pre>{@code
 * Toolkit.getDefaultToolkit().getSystemEventQueue().push(new GlobalErrorHandler());
 * }</pre>

 * <h2>Exception Routing</h2>
 * <ul>
 *   <li>{@link AuthorizationException} — routes to {@link ErrorDisplay} if present, otherwise
 *       prompts the user to go to {@link ControllerFrame#showLogin()} or continue browsing (guest mode).</li>
 *   <li>{@link AppException} — routes to an ancestor {@link ErrorDisplay} if present, otherwise shows a {@link JOptionPane}.</li>
 *   <li>{@link DataAccessException} and unexpected {@link Exception} — logs the stack trace and shows a generic dialog.</li>
 * </ul>
 */
public class GlobalErrorHandler extends EventQueue {

    @Override
    /**
     * Wraps every event dispatched on the EDT and catches uncaught runtime
     * exceptions so views do not need local try-catch blocks.
     */
    protected void dispatchEvent(AWTEvent event) {
        try {
            super.dispatchEvent(event);
        } catch (AuthorizationException ex) {
            handleAuthorizationError(event, ex.getMessage());
        } catch (AppException ex) {
            handleError(event, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (DataAccessException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                findWindow(event),
                "A database error occurred. Please try again.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(
                findWindow(event),
                "An unexpected system error occurred.",
                "System Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    /**
     * Routes authorization errors to an {@link ErrorDisplay} if present; otherwise
     * lets the user choose between logging in or continuing as a guest.
     */
    private void handleAuthorizationError(AWTEvent event, String message) {
        ErrorDisplay display = findErrorDisplay(event);
        if (display != null) {
            display.showError(message);
            return;
        }

        Object[] options = {"Go to Login", "Continue Browsing"};
        int choice = JOptionPane.showOptionDialog(
            findWindow(event),
            message,
            "Login Required",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE,
            null,
            options,
            options[0]
        );

        if (choice == 0) {
            redirectToLogin(event);
        }
    }

    /**
     * Sends application error messages to an {@link ErrorDisplay} if one encloses
     * the event target, or falls back to a {@link JOptionPane} dialog.
     */
    private void handleError(AWTEvent event, String message, String title, int messageType) {
        ErrorDisplay display = findErrorDisplay(event);
        if (display != null) {
            display.showError(message);
            return;
        }
        JOptionPane.showMessageDialog(findWindow(event), message, title, messageType);
    }

    /**
     * Walks up from the event target component to locate an {@link ErrorDisplay}.
     * Returns {@code null} if the component is not inside one.
     */
    private ErrorDisplay findErrorDisplay(AWTEvent event) {
        Component target = resolveTargetComponent(event);
        if (target == null) {
            return null;
        }
        if (target instanceof ErrorDisplay display) {
            return display;
        }
        return (ErrorDisplay) SwingUtilities.getAncestorOfClass(ErrorDisplay.class, target);
    }

    /**
     * Resolves the Swing component where the event actually occurred.
     */
    private Component resolveTargetComponent(AWTEvent event) {
        // MouseEvents arrive with the heavyweight Window as source; find the clicked child component
        if (event instanceof MouseEvent me && me.getSource() instanceof Component root) {
            Component deepest = SwingUtilities.getDeepestComponentAt(root, me.getX(), me.getY());
            return deepest != null ? deepest : root;
        }
        if (event.getSource() instanceof Component comp) {
            return comp;
        }
        return null;
    }

    /**
     * Closes any active dialog from the event and switches {@link ControllerFrame} to login.
     */
    private void redirectToLogin(AWTEvent event) {
        Window window = findWindow(event);
        if (window instanceof JDialog dialog) {
            dialog.dispose();
        }
        for (Frame frame : Frame.getFrames()) {
            if (frame instanceof ControllerFrame controller) {
                controller.showLogin();
            }
        }
    }

    /**
     * Finds the {@link Window} associated with the event for centering dialogs.
     */
    private Window findWindow(AWTEvent event) {
        // getWindowAncestor returns null if the source is already a Window
        if (event.getSource() instanceof Window window) {
            return window;
        }
        if (event.getSource() instanceof Component comp) {
            return SwingUtilities.getWindowAncestor(comp);
        }
        return null;
    }
}
