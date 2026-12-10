package net.rawya.neighbortmd.integration.db.to.entity;

import net.rawya.neighbortmd.integration.db._TO;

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
@Table(name = "sqlite_sequence"
        , schema = "public"
)
public class SqliteSequenceTO implements _TO, java.io.Serializable {
    private static final long serialVersionUID = 1L; /* Rewrite */

    // 使用上面宣告的變數建立表格的SQL指令
    public static final String CREATE_TABLE = "" + //
            "CREATE TABLE sqlite_sequence ( " +
            "   " + "name                 set" + //
            " , " + "seq                  set" + //
            //"CONSTRAINT Pk_noise PRIMARY KEY ( noise_id ) " +
            ")";

    private String name;

    private Long seq;
}
