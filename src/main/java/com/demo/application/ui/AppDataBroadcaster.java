package com.demo.application.ui;

import java.io.Serializable;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Simple broadcaster that pushes application-data change notifications to all
 * registered listeners (typically one per active {@link com.vaadin.ui.UI}).
 * <p>
 * Registration is keyed by a {@link DataChangeListener} callback. Views must
 * {@link #register(DataChangeListener) register} on attach and
 * {@link #unregister(DataChangeListener) unregister} on detach to avoid memory
 * leaks.
 * <p>
 * Thread-safe: the listener list is a {@link CopyOnWriteArrayList} so
 * broadcasts and (un)registrations can happen concurrently.
 */
public final class AppDataBroadcaster {

    private static final Logger LOGGER = LoggerFactory
            .getLogger(AppDataBroadcaster.class);

    public enum EntityType {
        PRODUCT, CATEGORY, USER, MESSAGE
    }

    /**
     * Functional callback interface for application data change notifications.
     */
    public interface DataChangeListener extends Serializable {

        /**
         * Called when application data (products, categories, etc.) has been
         * changed by any user.
         *
         * @param changedTypes
         *            changed entity types
         */
        void onDataChanged(EntityType... changedTypes);

        /**
         * Returns the entity types that this listener is interested in. If
         * empty, the listener will be notified of all changes.
         *
         * @return a collection of the listened entity types, can be empty but
         *         not {@code null}
         */
        Collection<EntityType> registeredTypes();
    }

    private static final CopyOnWriteArrayList<DataChangeListener> LISTENERS = new CopyOnWriteArrayList<>();

    private AppDataBroadcaster() {
        // utility class
    }

    /**
     * Registers a listener that will be notified when application data changes.
     *
     * @param listener
     *            the listener to register (must not be {@code null})
     */
    public static void register(DataChangeListener listener) {
        if (listener == null) {
            return;
        }
        LISTENERS.addIfAbsent(listener);
        LOGGER.debug("app_broadcaster_register: listenerCount={}",
                LISTENERS.size());
    }

    /**
     * Unregisters a previously registered listener.
     *
     * @param listener
     *            the listener to remove
     */
    public static void unregister(DataChangeListener listener) {
        LISTENERS.remove(listener);
        LOGGER.debug("app_broadcaster_unregister: listenerCount={}",
                LISTENERS.size());
    }

    /**
     * Notifies all registered listeners that application data has changed.
     * Listeners that throw are logged and skipped so that one failing UI does
     * not prevent others from being updated.
     */
    public static void broadcast(EntityType... changedTypes) {
        List<EntityType> types = Arrays.asList(changedTypes);
        LOGGER.info(
                "app_broadcaster_broadcast: listenerCount={}, changedTypes={}",
                LISTENERS.size(), types);
        for (DataChangeListener listener : LISTENERS) {
            Collection<EntityType> registeredTypes = listener.registeredTypes();
            // Only notify if the listener is interested in at least one of the
            // changed types. If the listener has no registered types, it is
            // interested in all.
            if (!registeredTypes.isEmpty() && registeredTypes.stream()
                    .noneMatch(t -> types.contains(t))) {
                continue;
            }
            try {
                listener.onDataChanged();
            } catch (Exception exception) {
                LOGGER.warn("app_broadcaster_listener_failed", exception);
            }
        }
    }
}
