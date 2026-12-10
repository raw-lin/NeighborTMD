package net.rawya.neighbortmd.integration.util;

import android.app.IntentService;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import org.apache.commons.collections4.queue.CircularFifoQueue;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 * </pre>
 */

public class EntityIntentService extends IntentService {

    private static final String LOG_TAG = EntityIntentService.class.getName();

    public static final String INTENT_SERVICE_NAME = EntityIntentService.class.getSimpleName();

    public static Intent intent = null;

    private static final String ACTION_FOO = "net.rawya.neighbortmd.integration.util.action.FOO";
    private static final String ACTION_BAZ = "net.rawya.neighbortmd.integration.util.action.BAZ";

    private static final String EXTRA_PARAM1 = "net.rawya.neighbortmd.integration.util.extra.PARAM1";
    private static final String EXTRA_PARAM2 = "net.rawya.neighbortmd.integration.util.extra.PARAM2";

    private CircularFifoQueue<Object> entityQueue;

    public EntityIntentService() {
        super(EntityIntentService.INTENT_SERVICE_NAME);
    }

    public static void startAction(Context context, String param1, String param2) {
        EntityIntentService.intent = new Intent(context, EntityIntentService.class);
        EntityIntentService.intent.setAction(EntityIntentService.ACTION_FOO);
        EntityIntentService.intent.putExtra(EntityIntentService.EXTRA_PARAM1, param1);
        EntityIntentService.intent.putExtra(EntityIntentService.EXTRA_PARAM2, param2);
        context.startService(EntityIntentService.intent);

        //context.getApplicationContext().getSystemService()
    }

    public void merge(Object to) {
        this.entityQueue.add(to);
    }

    @Override
    public void onCreate() {
        super.onCreate();

        this.entityQueue = new CircularFifoQueue();
        Log.d(LOG_TAG, "onCreate");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(LOG_TAG, "onDestroy");
    }

    @Override
    protected void onHandleIntent(Intent intent) {
        String action = intent.getAction();

        Log.d(LOG_TAG, "onHandleIntent: " + action);
        this.handleAction();
    }

    private void handleAction() {
        boolean isRuning = true;

        while (isRuning) {
            try {
                Object to = EntityManagerContext.entityQueue.poll();
                if (null == to) {
                    Thread.sleep(5 * 1000);
                } else {
                    Log.d(LOG_TAG, "runing merge");
                    EntityManagerContext.merge(to);
                }
            } catch (Throwable e) {
                Log.e(LOG_TAG, "", e);
            }

        }
    }
}
