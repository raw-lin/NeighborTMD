package net.rawya.neighbortmd.integration.db.to.entity;

import net.rawya.neighbortmd.integration.db._TO;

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

public class NoiseDataTO implements _TO, java.io.Serializable {

    private static final long serialVersionUID = 1L; /* Rewrite */

    // 使用上面宣告的變數建立表格的SQL指令
    public static final String CREATE_TABLE = "" + //
            "CREATE TABLE noise_data ( " + //
            " " + "noise_id             integer" + //
            "," + "noise_data_id        integer PRIMARY KEY AUTOINCREMENT" + //
            "," + "sample               short" + //
            "," + "FOREIGN KEY ( noise_id ) REFERENCES noise( noise_id )" + //
            //"CONSTRAINT Pk_noise_data PRIMARY KEY ( noise_data_id ) " + //
            ");";

    private Long noiseId;
    private short sample;

    public short getSample() {
        return sample;
    }

    public void setSample(short sample) {
        this.sample = sample;
    }

    public Long getNoiseId() {
        return noiseId;
    }

    public void setNoiseId(Long noiseId) {
        this.noiseId = noiseId;
    }
}
