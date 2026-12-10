package net.rawya.neighbortmd.service.delegate;

import net.rawya.neighbortmd.service.spi.NeighbortmdServiceProvider;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <p>
 * <pre>
 * $Author:$
 * $Revision: $
 * $Date:  $
 *
 * Description: $RCSfile: $
 * </pre>
 */
public class NeighbortmdServiceDelegate {

    private static NeighbortmdServiceDelegate instance = null;

    private NeighbortmdServiceProvider spi = null;

    //private Context context = null;

    public static NeighbortmdServiceProvider getInstance() {
        if (null == NeighbortmdServiceDelegate.instance) {
            synchronized (NeighbortmdServiceDelegate.class) {
                if (null == NeighbortmdServiceDelegate.instance) {
                    NeighbortmdServiceDelegate.instance = new NeighbortmdServiceDelegate();
                    NeighbortmdServiceDelegate.instance.init();
                }
            }
        } else if (null == NeighbortmdServiceDelegate.instance.spi) {
            synchronized (NeighbortmdServiceDelegate.class) {
                if (null == NeighbortmdServiceDelegate.instance.spi) {
                    NeighbortmdServiceDelegate.instance.init();
                }
            }
        }

        return NeighbortmdServiceDelegate.instance.spi;
    }

    private NeighbortmdServiceDelegate() {

    }

    private void init() {
//		this.hiTravelService = (HiTravelServiceView) Proxy.newProxyInstance(
//				this.getClass().getClassLoader(),
//				new Class[] { HiTravelServiceView.class },
//				new HiTravelServiceInvocationHandler(HiTravelService
//						.getInstance()));

        this.spi = NeighbortmdServiceProvider.getInstance();
    }
}
