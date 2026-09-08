package com.demo.application.ui;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Collection;
import java.util.Collections;

import org.junit.After;
import org.junit.Test;

import com.demo.application.ui.AppDataBroadcaster.DataChangeListener;
import com.demo.application.ui.AppDataBroadcaster.EntityType;

/**
 * Tests for {@link AppDataBroadcaster}.
 */
public class AppDataBroadcasterTest {

    @After
    public void tearDown() {
        // Broadcaster listener list is static, so unregister anything we
        // registered to avoid leaking state into other tests.
        RecordingListener.ALL.forEach(AppDataBroadcaster::unregister);
        RecordingListener.ALL.clear();
    }

    @Test
    public void register_ignoresNullListenerWithoutThrowing() {
        AppDataBroadcaster.register(null);

        // No exception should have been thrown and no listener should have
        // been added, so broadcasting should not fail either.
        AppDataBroadcaster.broadcast(EntityType.PRODUCT);
    }

    @Test
    public void broadcast_catchesExceptionThrownByListenerAndContinues() {
        RecordingListener failing = new RecordingListener(true);
        RecordingListener afterFailing = new RecordingListener(false);
        AppDataBroadcaster.register(failing);
        AppDataBroadcaster.register(afterFailing);

        AppDataBroadcaster.broadcast(EntityType.PRODUCT);

        assertTrue("Listener that throws should still be invoked",
                failing.invoked);
        assertTrue(
                "Listener registered after the failing one should still be notified",
                afterFailing.invoked);
    }

    @Test
    public void broadcast_doesNotNotifyListenerNotInterestedInChangedTypes() {
        RecordingListener uninterested = new RecordingListener(false,
                EntityType.USER);
        AppDataBroadcaster.register(uninterested);

        AppDataBroadcaster.broadcast(EntityType.PRODUCT);

        assertFalse(
                "Listener not registered for the changed type should not be notified",
                uninterested.invoked);
    }

    private static final class RecordingListener implements DataChangeListener {

        static final java.util.List<RecordingListener> ALL = new java.util.ArrayList<>();

        private final boolean throwOnNotify;
        private final Collection<EntityType> types;
        private boolean invoked;

        RecordingListener(boolean throwOnNotify, EntityType... types) {
            this.throwOnNotify = throwOnNotify;
            this.types = types.length == 0 ? Collections.emptyList()
                    : java.util.Arrays.asList(types);
            ALL.add(this);
        }

        @Override
        public void onDataChanged(EntityType... changedTypes) {
            invoked = true;
            if (throwOnNotify) {
                throw new RuntimeException("simulated listener failure");
            }
        }

        @Override
        public Collection<EntityType> registeredTypes() {
            return types;
        }
    }
}
