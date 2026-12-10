package net.rawya.neighbortmd.service.sto;

import java.io.Serializable;
import java.util.Date;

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

public class NoiseSTO implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long noiseId;
    private Date noiseDate;
    private boolean pattern;

    public Long getNoiseId() {
        return noiseId;
    }

    public void setNoiseId(Long noiseId) {
        this.noiseId = noiseId;
    }

    public Date getNoiseDate() {
        return noiseDate;
    }

    public void setNoiseDate(Date noiseDate) {
        this.noiseDate = noiseDate;
    }

    public boolean isPattern() {
        return pattern;
    }

    public void setPattern(boolean pattern) {
        this.pattern = pattern;
    }
}
