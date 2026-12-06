package com.lostandfound.ui;

import com.lostandfound.controller.ControllerFrame;
import com.lostandfound.exception.AppException;
import com.lostandfound.exception.AuthorizationException;
import com.lostandfound.exception.DataAccessException;

import javax.swing.*;
import java.awt.*;

/**
 * Global Swing {@link EventQueue} wrapper that catches uncaught runtime exceptions
 * thrown during UI event handling so individual views do not need {@code try-catch} blocks.
 *
 * <p>Install once at application startup before launching the UI:
 * {@code Toolkit.getDefaultToolkit().getSystemEventQueue().push(new GlobalErrorHandler());}</p>
 *
 * <ul>
 *   <li>{@link AuthorizationException} — displays the message and returns to {@link ControllerFrame#showLogin()}.</li>
 *   <li>{@link AppException} — routes to an ancestor {@link ErrorDisplay} if present, otherwise shows a {@link JOptionPane}.</li>
 *   <li>{@link DataAccessException} and unexpected {@link Exception} — logs the error and shows a generic dialog.</li>
 * </ul>
 */

public class GlobalErrorHandler extends EventQueue {

    @Override
    protected void dispatchEvent(AWTEvent event) {
        try {
            super.dispatchEvent(event);
        } catch (AuthorizationException ex) {
            handleError(event, ex.getMessage(), "Access Denied", JOptionPane.WARNING_MESSAGE);
            redirectToLogin(event);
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

    private void handleError(AWTEvent event, String message, String title, int messageType) {
        if (event.getSource() instanceof Component comp) {
            ErrorDisplay display = (ErrorDisplay) SwingUtilities.getAncestorOfClass(ErrorDisplay.class, comp);
            if (display != null) {
                display.showError(message);
                return;
            }
        }
        JOptionPane.showMessageDialog(findWindow(event), message, title, messageType);
    }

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

    private Window findWindow(AWTEvent event) {
        if (event.getSource() instanceof Component comp) {
            return SwingUtilities.getWindowAncestor(comp);
        }
        return null;
    }
}
