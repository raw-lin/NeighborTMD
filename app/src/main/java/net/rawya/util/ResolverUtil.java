package net.rawya.util;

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

public final class ResolverUtil {
    private ClassLoader classloader;

    public ClassLoader getClassLoader() {
        return this.classloader != null ? this.classloader : (this.classloader = Loader.getClassLoader(ResolverUtil.class, null));
    }

    public void findInPackage(String packageName) {

    }
}
