package net.rawya.neighbortmd.ui.main;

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

import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.ToggleButton;

import net.rawya.neighbortmd.R;
import net.rawya.neighbortmd.layout.listener.ButtonFightBackListener;
import net.rawya.neighbortmd.layout.listener.CheckBoxFilterLowerBinListener;
import net.rawya.neighbortmd.layout.listener.FightBackOnListener;
import net.rawya.neighbortmd.layout.listener.FightBackScheduleOnListener;
import net.rawya.neighbortmd.layout.listener.FiredAllTheTimeListener;
import net.rawya.neighbortmd.layout.listener.SeekBarGainListener;
import net.rawya.neighbortmd.layout.listener.SeekBarMagFactorListener;
import net.rawya.neighbortmd.layout.listener.SeekBarVolumeFactorListener;
import net.rawya.neighbortmd.layout.listener.SeekBarVolumeListener;
import net.rawya.neighbortmd.layout.listener.ToggleButtonMicListener;
import net.rawya.neighbortmd.service.delegate.NeighbortmdServiceDelegate;
import net.rawya.neighbortmd.util.PropsUtil;

public class MonitorFragment extends Fragment {

    private static final String LOG_TAG = MonitorFragment.class.getName();

    public static final int RESOURCE = R.layout.fragment_monitor;

    private MainViewModel mViewModel;

    private OnFragmentInteractionListener mListener;

    public static MonitorFragment newInstance() {
        MonitorFragment fragment = new MonitorFragment();
        Bundle args = new Bundle();

        fragment.setArguments(args);

        return fragment;
    }

    public MonitorFragment() {
        super();
    }

    private void process(View rootView) {
        Log.d(LOG_TAG, "process: " );

        //super.getFragmentManager().findFragmentById(MonitorFragment.RESOURCE);

        {
            new ToggleButtonMicListener(rootView, (ToggleButton) rootView.findViewById(ToggleButtonMicListener.RESOURCE)).render();
        }

        {
             new SeekBarVolumeListener(rootView, (SeekBar) rootView.findViewById(R.id.seekBarVolume)).render();
        }

        {
            new ButtonFightBackListener(rootView, (Button) rootView.findViewById(R.id.buttonFightBackForce)).render();
        }

        {
            new SeekBarGainListener(rootView, (SeekBar) rootView.findViewById(R.id.seekBarGain)).render();
        }

        {
            new SeekBarMagFactorListener(rootView, (SeekBar) rootView.findViewById(R.id.seekBarMagFactor)).render();
        }

        {
            new SeekBarVolumeFactorListener(rootView, (SeekBar) rootView.findViewById(R.id.seekBarVolumeFactor)).render();
        }

        {
            new FiredAllTheTimeListener(rootView, (CheckBox) rootView.findViewById(R.id.checkBoxFiredAllTheTime)).render();
        }

        {
            new FightBackScheduleOnListener(rootView, (CheckBox) rootView.findViewById(R.id.checkFightBackScheduleOn)).render();
        }

        {
            new CheckBoxFilterLowerBinListener(rootView, (CheckBox) rootView.findViewById(R.id.checkBoxFilterLowerBin)).render();
        }

        {
            new FightBackOnListener(rootView, (CheckBox) rootView.findViewById(R.id.checkBoxFightBackOn)).render();
        }
    }




    // This event is triggered soon after onCreateView().
    // Any view setup should occur here.  E.g., view lookups and attaching view listeners.
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        Log.d(LOG_TAG, "onViewCreated: ");
        this.process(view);
        // Setup any handles to view objects here
        // EditText etFoo = (EditText) view.findViewById(R.id.etFoo);
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        Log.d(LOG_TAG, "onCreateView: ");
        View rootView = inflater.inflate(MonitorFragment.RESOURCE, container, false);
        //this.process(rootView);
        return inflater.inflate(R.layout.fragment_monitor, container, false);
    }

//    @Override
//    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
//        super.onActivityCreated(savedInstanceState);
//        mViewModel = new ViewModelProvider(this).get(MainViewModel.class);
//        // TODO: Use the ViewModel
//    }

//    @Override
//    public void onCreate(Bundle savedInstanceState) {
//
//        Log.d(LOG_TAG, "onCreate: ");
//
//        //this.getActivity().getLayoutInflater().inflate(MonitorFragment.RESOURCE, container, false);
//
//        //View view = inflater.inflate(R.layout.fragment_monitorx, container, false);
//
//
//
//        super.onCreate(savedInstanceState);
//    }

//    // TODO: Rename method, update argument and hook method into UI event
//    public void onButtonPressed(Uri uri) {
//        Log.d(LOG_TAG, "onButtonPressed uri: " + uri);
//
//        if (mListener != null) {
//            mListener.onFragmentInteraction(uri);
//        }
//    }

//    @Override
//    public void onAttach(Context context) {
//        super.onAttach(context);
//        if (context instanceof OnFragmentInteractionListener) {
//            mListener = (OnFragmentInteractionListener) context;
//        } else {
//            throw new RuntimeException(context.toString()
//                    + " must implement OnFragmentInteractionListener");
//        }
//    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(LOG_TAG, "onDetach: ");
        mListener = null;

        PropsUtil.getInstance().commit(NeighbortmdServiceDelegate.getInstance().getAudioEvent());
    }

    public interface OnFragmentInteractionListener {
        // TODO: Update argument type and name
        void onFragmentInteraction(Uri uri);
    }
}