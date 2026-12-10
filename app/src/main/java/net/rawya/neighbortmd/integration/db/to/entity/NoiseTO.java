package net.rawya.neighbortmd.integration.db.to.entity;

import net.rawya.neighbortmd.integration.db._TO;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.Entity;
import javax.persistence.PersistenceContext;
import javax.persistence.Table;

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

@PersistenceContext(unitName = "neighbortmd") /* Rewrite */
@Entity
@Table(name = "noise"
        , schema = "public"
)
public class NoiseTO implements _TO, java.io.Serializable {
    private static final long serialVersionUID = 1L; /* Rewrite */

    // 使用上面宣告的變數建立表格的SQL指令
    public static final String CREATE_TABLE = "" + //
            "CREATE TABLE noise ( " +
            "   " + "noise_id             integer PRIMARY KEY AUTOINCREMENT" + //
            " , " + "noise_timestamp           timestamp NOT NULL DEFAULT DATETIME DEFAULT CURRENT_TIMESTAMP" + //
            " , " + "pattern              boolean  DEFAULT false" + //
            //"CONSTRAINT Pk_noise PRIMARY KEY ( noise_id ) " +
            ")";

    private Long noiseId;
    private Timestamp noiseTimestamp;
    private boolean pattern;

    private Set<NoiseDataTO> noiseDataTOs = new HashSet<NoiseDataTO>(0);


    public boolean isPattern() {
        return pattern;
    }

    public void setPattern(boolean pattern) {
        this.pattern = pattern;
    }

    public Timestamp getNoiseTimestamp() {
        return noiseTimestamp;
    }

    public void setNoiseTimestamp(Timestamp noiseTimestamp) {
        this.noiseTimestamp = noiseTimestamp;
    }

    public Long getNoiseId() {
        return noiseId;
    }

    public void setNoiseId(Long noiseId) {
        this.noiseId = noiseId;
    }

    public Set<NoiseDataTO> getNoiseDataTOs() {
        return noiseDataTOs;
    }

    public void setNoiseDataTOs(Set<NoiseDataTO> noiseDataTOs) {
        this.noiseDataTOs = noiseDataTOs;
    }
}
