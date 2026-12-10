package net.rawya.neighbortmd.integration.spi;

//import javax.persistence.Column;
//import javax.persistence.Entity;
//import javax.persistence.Id;
//import javax.persistence.PersistenceContext;
//import javax.persistence.Table;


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

public class NeighbortmdIntegrationService {

    private static final String LOG_TAG = NeighbortmdIntegrationService.class.getName();

    private static NeighbortmdIntegrationService instance = null;

    public static NeighbortmdIntegrationService getInstance() {
        if (null == NeighbortmdIntegrationService.instance) {
            synchronized (NeighbortmdIntegrationService.class) {
                if (null == NeighbortmdIntegrationService.instance) {
                    NeighbortmdIntegrationService.instance = new NeighbortmdIntegrationService();
                    NeighbortmdIntegrationService.instance.init();
                }
            }
        }

        return NeighbortmdIntegrationService.instance;
    }

    private void init() {

    }
}
