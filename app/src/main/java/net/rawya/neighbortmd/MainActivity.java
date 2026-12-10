package net.rawya.neighbortmd;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.util.Log;

import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.ui.main.MainFragment;
import net.rawya.neighbortmd.ui.main.MonitorFragment;
import net.rawya.neighbortmd.util.AppUtil;
import net.rawya.neighbortmd.util.PropsUtil;

import org.apache.commons.lang3.exception.ExceptionUtils;

public class MainActivity extends AppCompatActivity {

    private static final String LOG_TAG = MainActivity.class.getName();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main_activity);

        try {
            AppUtil.getAppUtil().takeWakeUp();
        } catch (Throwable th) {
            System.err.println(LOG_TAG + " - " + ExceptionUtils.getMessage(th));
            System.err.println(LOG_TAG + " - " + ExceptionUtils.getStackTrace(th));
            Log.e(LOG_TAG, "", th);
        }

        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    //.replace(R.id.container, MainFragment.newInstance())
                    .replace(R.id.container, MonitorFragment.newInstance()).commitNow();
        }
    }

    @Override
    protected void onStop() {
        // background had call
        Log.d(LOG_TAG, "onStop: ");

        AppUtil.getApplication().onTerminate();

        super.onStop();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        Log.d(LOG_TAG, "onWindowFocusChanged: ");

        PropsUtil.getInstance().commit(NeighbortmdServiceDelegate.getInstance().getAudioEvent());

        super.onWindowFocusChanged(hasFocus);
    }
}