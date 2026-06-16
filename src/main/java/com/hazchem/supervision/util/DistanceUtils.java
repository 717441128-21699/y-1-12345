package com.hazchem.supervision.util;

public class DistanceUtils {

    private static final double EARTH_RADIUS = 6371.393;

    public static double calculateDistance(double lon1, double lat1, double lon2, double lat2) {
        double radLat1 = Math.toRadians(lat1);
        double radLat2 = Math.toRadians(lat2);
        double a = radLat1 - radLat2;
        double b = Math.toRadians(lon1) - Math.toRadians(lon2);
        double s = 2 * Math.asin(Math.sqrt(Math.pow(Math.sin(a / 2), 2) +
                Math.cos(radLat1) * Math.cos(radLat2) * Math.pow(Math.sin(b / 2), 2)));
        s = s * EARTH_RADIUS;
        return Math.round(s * 1000.0);
    }

    public static boolean isPointInRadius(double pointLon, double pointLat,
                                           double centerLon, double centerLat, double radiusMeters) {
        double distance = calculateDistance(pointLon, pointLat, centerLon, centerLat);
        return distance <= radiusMeters;
    }

    public static boolean isPointNearRoute(double pointLon, double pointLat,
                                            double[][] routePoints, double thresholdMeters) {
        if (routePoints == null || routePoints.length < 2) {
            return false;
        }

        double minDistance = Double.MAX_VALUE;
        for (int i = 0; i < routePoints.length - 1; i++) {
            double dist = pointToSegmentDistance(pointLon, pointLat,
                    routePoints[i][0], routePoints[i][1],
                    routePoints[i + 1][0], routePoints[i + 1][1]);
            if (dist < minDistance) {
                minDistance = dist;
            }
        }

        return minDistance <= thresholdMeters;
    }

    private static double pointToSegmentDistance(double px, double py,
                                                  double x1, double y1,
                                                  double x2, double y2) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double lengthSquared = dx * dx + dy * dy;

        if (lengthSquared == 0) {
            return calculateDistance(px, py, x1, y1);
        }

        double t = ((px - x1) * dx + (py - y1) * dy) / lengthSquared;
        t = Math.max(0, Math.min(1, t));

        double nearX = x1 + t * dx;
        double nearY = y1 + t * dy;

        return calculateDistance(px, py, nearX, nearY);
    }
}
