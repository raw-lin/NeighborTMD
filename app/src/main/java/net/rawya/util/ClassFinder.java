package net.rawya.util;

//import org.apache.commons.logging.Log;
//import org.apache.commons.logging.LogFactory;

/**
 * Copyright (c) RawYa HOME. All rights reserved.
 * <p>
 * <pre>
 * $Author: rawlin $
 * $Revision: 1.6 $
 * $Date: 2014/01/09 16:25:16 $
 * </pre>
 */
public class ClassFinder {
//    protected static Log LOG = LogFactory.getLog(ClassFinder.class);
//
//    private static ClassFinder instance = null;
//
//    public static ClassFinder getInstance() {
//        if (ClassFinder.instance == null) {
//            synchronized (ClassFinder.class) {
//                if (ClassFinder.instance == null) {
//                    ClassFinder.instance = new ClassFinder();
//                    ClassFinder.instance.render();
//                }
//            }
//        }
//        return ClassFinder.instance;
//    }
//
//    private void render() {
//
//    }
//
//    public List<Class<?>> findClassesInPackage(String packageName) {
//        List<Class<?>> clazzs = new ArrayList<Class<?>>();
//
//        ClassLoader cld = Thread.currentThread().getContextClassLoader();
//        String path = packageName.replace('.', '/');
//
//        Enumeration<URL> urls = null;
//        try {
//            urls = cld.getResources(path);
//        } catch (Exception e) {
//            LOG.error("", e);
//        }
//
//        while (null != urls && urls.hasMoreElements()) {
//            try {
//                String urlPath = urls.nextElement().getFile();
//                urlPath = URLDecoder.decode(urlPath, "UTF-8");
//
//                // If it's a file in a directory, trim the stupid file: spec
//                if (urlPath.startsWith("file:")) {
//                    urlPath = urlPath.substring(5);
//                }
//
//                // Else it's in a JAR, grab the path to the jar
//                if (urlPath.indexOf('!') > 0) {
//                    urlPath = urlPath.substring(0, urlPath.indexOf('!'));
//                }
//
//                File file = new File(urlPath);
//                if (file.isDirectory()) {
//                    this.loadImplementationsInDirectory(packageName, file,
//                            clazzs);
//                } else {
//                    this.loadImplementationsInJar(packageName, file, clazzs);
//                }
//            } catch (IOException ioe) {
//                if (LOG.isWarnEnabled()) {
//                    LOG.warn("could not read entries", ioe);
//                }
//            }
//        }
//
//        return clazzs;
//    }
//
//    private void loadImplementationsInDirectory(String parent, File location,
//                                                List<Class<?>> clazzs) {
//        File[] files = location.listFiles();
//        StringBuilder builder = null;
//
//        for (File file : files) {
//            builder = new StringBuilder();
//            builder.append(parent).append("/").append(file.getName());
//            String packageOrClass = (parent == null ? file.getName() : builder
//                    .toString());
//
//            LOG.debug("packageOrClass: " + packageOrClass);
//
//            if (file.isDirectory()) {
//                this.loadImplementationsInDirectory(packageOrClass, file,
//                        clazzs);
//            } else {
//                if (0 < StringUtils.lastIndexOf(packageOrClass, ".class")) {
//
//                    String className = StringUtils.replace(packageOrClass, "/",
//                            ".");
//                    className = StringUtils.removeEnd(className, ".class");
//                    LOG.debug("className: " + className);
//
//                    if (0 == StringUtils.indexOf(className,
//                            StringUtils.replace(parent, "/", "."))) {
//                        try {
//                            clazzs.add(Class.forName(className));
//                        } catch (Exception e) {
//                            LOG.error("", e);
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    private void loadImplementationsInJar(String parent, File jarfile,
//                                          List<Class<?>> clazzs) {
//
//        try {
//            LOG.debug("parent: " + parent);
//
//            JarEntry entry;
//            JarInputStream jarStream = new JarInputStream(new FileInputStream(
//                    jarfile));
//
//            while ((entry = jarStream.getNextJarEntry()) != null) {
//                String name = entry.getName();
//                name = StringUtils.replace(name, "/", ".");
//                LOG.debug("name: " + name);
//
//                if (!entry.isDirectory() && name.startsWith(parent)) {
//                    if (0 <= StringUtils.lastIndexOf(name, ".class")) {
//
//                        String className = StringUtils
//                                .removeEnd(name, ".class");
//                        LOG.info("className: " + className);
//
//                        try {
//                            clazzs.add(Class.forName(className));
//                        } catch (Exception e) {
//                            LOG.error("", e);
//                        }
//                    }
//                }
//            }
//
//            jarStream.close();
//        } catch (Exception e) {
//            LOG.error("Could not search jar file '" + jarfile
//                            + "' for classes matching criteria: due to an IOException",
//                    e);
//        }
//    }
}
