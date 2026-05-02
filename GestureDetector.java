package com.gesturegame;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

/**
 * Gesture detector that works in two modes:
 *
 *  REAL  — uses OpenCV via reflection when opencv-480.jar + native lib are present.
 *  SIM   — auto-fallback simulation that cycles gestures; no webcam needed.
 *
 * All OpenCV classes are accessed via reflection so this file compiles
 * cleanly even when the OpenCV JAR is absent from the classpath.
 */
public class GestureDetector implements Runnable {

    // ── Gesture enum ───────────────────────────────────────────────
    public enum Gesture {
        NONE, OPEN_PALM, FIST, ONE_FINGER, TWO_FINGERS, THREE_FINGERS
    }

    // ── State ──────────────────────────────────────────────────────
    private final AtomicBoolean  running = new AtomicBoolean(false);
    private final AtomicReference<GestureResult> latest =
            new AtomicReference<>(new GestureResult());

    private Consumer<GestureResult> onResult;
    private boolean opencvAvailable = false;

    // ── Public API ─────────────────────────────────────────────────
    public void setOnResult(Consumer<GestureResult> cb) { this.onResult = cb; }
    public GestureResult getLatest() { return latest.get(); }

    public void start() {
        opencvAvailable = checkOpenCV();
        running.set(true);
        Thread t = new Thread(this, "GestureDetector");
        t.setDaemon(true);
        t.start();
    }

    public void stop() { running.set(false); }

    // ── Main loop ──────────────────────────────────────────────────
    @Override
    public void run() {
        if (opencvAvailable) {
            runOpenCV();
        } else {
            System.out.println("[GestureDetector] OpenCV unavailable — using simulated gestures.");
            runSimulated();
        }
    }

    // ── OpenCV path (reflection) ───────────────────────────────────
    private void runOpenCV() {
        try {
            // Load classes via reflection
            Class<?> videoCaptureClass = Class.forName("org.opencv.videoio.VideoCapture");
            Class<?> matClass          = Class.forName("org.opencv.core.Mat");
            Class<?> imgprocClass      = Class.forName("org.opencv.imgproc.Imgproc");
            Class<?> coreClass         = Class.forName("org.opencv.core.Core");
            Class<?> scalarClass       = Class.forName("org.opencv.core.Scalar");
            Class<?> sizeClass         = Class.forName("org.opencv.core.Size");

            // VideoCapture capture = new VideoCapture(0)
            Object capture = videoCaptureClass.getConstructor(int.class).newInstance(0);
            boolean isOpened = (boolean) videoCaptureClass.getMethod("isOpened").invoke(capture);

            if (!isOpened) {
                System.out.println("[GestureDetector] No webcam found — switching to simulated mode.");
                videoCaptureClass.getMethod("release").invoke(capture);
                runSimulated();
                return;
            }

            // Skin HSV range
            Object skinLow  = scalarClass.getConstructor(double.class, double.class, double.class)
                                         .newInstance(0.0, 20.0, 70.0);
            Object skinHigh = scalarClass.getConstructor(double.class, double.class, double.class)
                                         .newInstance(20.0, 255.0, 255.0);

            Object frame   = matClass.getConstructor().newInstance();
            Object resized = matClass.getConstructor().newInstance();
            Object hsv     = matClass.getConstructor().newInstance();
            Object mask    = matClass.getConstructor().newInstance();

            // Kernel for morphology
            Object kernelSize = sizeClass.getConstructor(double.class, double.class).newInstance(5.0, 5.0);
            int MORPH_ELLIPSE = (int) imgprocClass.getField("MORPH_ELLIPSE").get(null);
            Object kernel = imgprocClass.getMethod("getStructuringElement", int.class, sizeClass)
                                        .invoke(null, MORPH_ELLIPSE, kernelSize);

            int COLOR_BGR2HSV = (int) imgprocClass.getField("COLOR_BGR2HSV").get(null);
            int MORPH_OPEN    = (int) imgprocClass.getField("MORPH_OPEN").get(null);
            int MORPH_CLOSE   = (int) imgprocClass.getField("MORPH_CLOSE").get(null);

            Object frameSize = sizeClass.getConstructor(double.class, double.class).newInstance(320.0, 240.0);

            while (running.get()) {
                boolean read = (boolean) videoCaptureClass.getMethod("read", matClass).invoke(capture, frame);
                boolean empty = (boolean) matClass.getMethod("empty").invoke(frame);
                if (!read || empty) continue;

                // Flip + resize
                coreClass.getMethod("flip", matClass, matClass, int.class).invoke(null, frame, frame, 1);
                imgprocClass.getMethod("resize", matClass, matClass, sizeClass)
                            .invoke(null, frame, resized, frameSize);

                // HSV + skin mask
                imgprocClass.getMethod("cvtColor", matClass, matClass, int.class)
                            .invoke(null, resized, hsv, COLOR_BGR2HSV);
                coreClass.getMethod("inRange", matClass, scalarClass, scalarClass, matClass)
                         .invoke(null, hsv, skinLow, skinHigh, mask);

                imgprocClass.getMethod("morphologyEx", matClass, matClass, int.class, matClass)
                            .invoke(null, mask, mask, MORPH_OPEN, kernel);
                imgprocClass.getMethod("morphologyEx", matClass, matClass, int.class, matClass)
                            .invoke(null, mask, mask, MORPH_CLOSE, kernel);

                // Find contours
                java.util.List<Object> contours = new java.util.ArrayList<>();
                Object hierarchy = matClass.getConstructor().newInstance();
                int RETR_EXTERNAL      = (int) imgprocClass.getField("RETR_EXTERNAL").get(null);
                int CHAIN_APPROX_SIMPLE= (int) imgprocClass.getField("CHAIN_APPROX_SIMPLE").get(null);
                Class<?> matOfPointClass = Class.forName("org.opencv.core.MatOfPoint");

                @SuppressWarnings("unchecked")
                java.util.List<Object> contourList = new java.util.ArrayList<>();
                imgprocClass.getMethod("findContours", matClass, java.util.List.class, matClass, int.class, int.class)
                            .invoke(null, mask, contourList, hierarchy, RETR_EXTERNAL, CHAIN_APPROX_SIMPLE);

                GestureResult result = new GestureResult();

                if (!contourList.isEmpty()) {
                    Object hand = getLargestContour(contourList, imgprocClass, matOfPointClass);
                    double area = (double) imgprocClass.getMethod("contourArea", matClass)
                                                       .invoke(null, hand);
                    if (area > 3000) {
                        // Bounding rect
                        Class<?> rectClass = Class.forName("org.opencv.core.Rect");
                        Object bounds = imgprocClass.getMethod("boundingRect", matClass).invoke(null, hand);
                        int bx = (int) rectClass.getField("x").get(bounds);
                        int by = (int) rectClass.getField("y").get(bounds);
                        int bw = (int) rectClass.getField("width").get(bounds);
                        int bh = (int) rectClass.getField("height").get(bounds);

                        result.handX = (bx + bw / 2.0) / 320.0;
                        result.handY = (by + bh / 2.0) / 240.0;
                        result.handDetected = true;
                        result.fingerCount  = countFingersReflective(hand, imgprocClass);
                        result.gesture      = mapGesture(result.fingerCount);
                    }
                }

                publish(result);
                Thread.sleep(33);
            }

            videoCaptureClass.getMethod("release").invoke(capture);

        } catch (Exception e) {
            System.err.println("[GestureDetector] OpenCV error: " + e.getMessage() + " — switching to simulated.");
            runSimulated();
        }
    }

    private Object getLargestContour(java.util.List<Object> contours,
                                     Class<?> imgprocClass, Class<?> matOfPointClass) throws Exception {
        Object largest = contours.get(0);
        double maxArea = 0;
        for (Object c : contours) {
            double a = (double) imgprocClass.getMethod("contourArea", Class.forName("org.opencv.core.Mat"))
                                            .invoke(null, c);
            if (a > maxArea) { maxArea = a; largest = c; }
        }
        return largest;
    }

    private int countFingersReflective(Object contour, Class<?> imgprocClass) {
        try {
            Class<?> matOfIntClass  = Class.forName("org.opencv.core.MatOfInt");
            Class<?> matOfInt4Class = Class.forName("org.opencv.core.MatOfInt4");
            Class<?> matClass       = Class.forName("org.opencv.core.Mat");

            Object hull = matOfIntClass.getConstructor().newInstance();
            imgprocClass.getMethod("convexHull", matClass, matOfIntClass).invoke(null, contour, hull);

            int rows = (int) matOfIntClass.getMethod("rows").invoke(hull);
            if (rows < 3) return 0;

            Object defects = matOfInt4Class.getConstructor().newInstance();
            imgprocClass.getMethod("convexityDefects", matClass, matOfIntClass, matOfInt4Class)
                        .invoke(null, contour, hull, defects);

            int[] defectArr = (int[]) matOfInt4Class.getMethod("toArray").invoke(defects);
            int fingers = 0;

            for (int i = 0; i + 3 < defectArr.length; i += 4) {
                float depth = defectArr[i + 3] / 256f;
                if (depth > 20) {
                    int start = defectArr[i];
                    int end   = defectArr[i + 1];
                    int far   = defectArr[i + 2];

                    double[] s = (double[]) matClass.getMethod("get", int.class, int.class)
                                                    .invoke(contour, start, 0);
                    double[] e = (double[]) matClass.getMethod("get", int.class, int.class)
                                                    .invoke(contour, end, 0);
                    double[] f = (double[]) matClass.getMethod("get", int.class, int.class)
                                                    .invoke(contour, far, 0);

                    if (s != null && e != null && f != null && angleBetween(s, f, e) < 90)
                        fingers++;
                }
            }
            return Math.min(fingers + 1, 5);
        } catch (Exception ex) {
            return 0;
        }
    }

    private double angleBetween(double[] a, double[] b, double[] c) {
        double ab = Math.sqrt(Math.pow(b[0]-a[0],2) + Math.pow(b[1]-a[1],2));
        double bc = Math.sqrt(Math.pow(b[0]-c[0],2) + Math.pow(b[1]-c[1],2));
        double ac = Math.sqrt(Math.pow(a[0]-c[0],2) + Math.pow(a[1]-c[1],2));
        return Math.toDegrees(Math.acos((ab*ab + bc*bc - ac*ac) / (2*ab*bc + 1e-6)));
    }

    private Gesture mapGesture(int fingers) {
        return switch (fingers) {
            case 0  -> Gesture.FIST;
            case 1  -> Gesture.ONE_FINGER;
            case 2  -> Gesture.TWO_FINGERS;
            case 3  -> Gesture.THREE_FINGERS;
            default -> Gesture.OPEN_PALM;
        };
    }

    // ── Simulated fallback ─────────────────────────────────────────
    private void runSimulated() {
        Gesture[] cycle = {
            Gesture.OPEN_PALM, Gesture.ONE_FINGER,
            Gesture.TWO_FINGERS, Gesture.FIST, Gesture.OPEN_PALM
        };
        int gi = 0;
        long lastSwitch = System.currentTimeMillis();

        while (running.get()) {
            long now = System.currentTimeMillis();
            if (now - lastSwitch > 2000) {
                gi = (gi + 1) % cycle.length;
                lastSwitch = now;
            }

            GestureResult r = new GestureResult();
            r.handDetected = true;
            r.handX        = 0.3 + 0.4 * Math.abs(Math.sin(now / 2000.0));
            r.handY        = 0.3 + 0.3 * Math.abs(Math.cos(now / 3000.0));
            r.gesture      = cycle[gi];
            r.fingerCount  = gi;
            publish(r);

            try { Thread.sleep(33); } catch (InterruptedException ignored) {}
        }
    }

    // ── Helpers ────────────────────────────────────────────────────
    private void publish(GestureResult r) {
        latest.set(r);
        if (onResult != null) onResult.accept(r);
    }

    private boolean checkOpenCV() {
        try {
            Class.forName("org.opencv.core.Core");
            return true;
        } catch (ClassNotFoundException e) {
            return false;
        }
    }

    // ── Result DTO ─────────────────────────────────────────────────
    public static class GestureResult {
        public boolean handDetected = false;
        public double  handX        = 0.5;
        public double  handY        = 0.5;
        public int     fingerCount  = 0;
        public Gesture gesture      = Gesture.NONE;
    }
}
