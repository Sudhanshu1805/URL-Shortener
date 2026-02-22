package com.sudhanshu.urlshortener.util;

import java.net.URI;
import java.net.URISyntaxException;

public class UrlNormalizer {

    private UrlNormalizer(){}

    public static String normalize(String raw){
        if (raw == null) throw new IllegalArgumentException("url is null");
        String trimmed = raw.trim();

        URI uri;
        try{
            uri = new URI(trimmed);
        }
        catch (URISyntaxException e){
            throw new IllegalArgumentException("invalid URL syntax");
        }

        String scheme = uri.getScheme();
        if (scheme == null) throw new IllegalArgumentException("missing url scheme");
        String lowerScheme = scheme.toLowerCase();

        if(!lowerScheme.equals("http") && !lowerScheme.equals("https")){
            throw new IllegalArgumentException("only http/https allowed");
        }

        String host = uri.getHost();
        // Some URIs (like http://localhost) may return null host; fallback via authority parsing
        if (host == null && uri.getAuthority() != null) {
            String auth = uri.getAuthority();
            int at = auth.indexOf('@'); // strip userinfo if any
            String hostPort = at >= 0 ? auth.substring(at + 1) : auth;
            int colon = hostPort.indexOf(':');
            host = (colon >= 0) ? hostPort.substring(0, colon) : hostPort;
        }
        if (host == null || host.isBlank()) {
            throw new IllegalArgumentException("missing host");
        }
        String lowerHost = host.toLowerCase();

        int port = uri.getPort();
        // strip default ports
        String portPart = "";
        if (port != -1) {
            boolean isDefaultHttp = lowerScheme.equals("http") && port == 80;
            boolean isDefaultHttps = lowerScheme.equals("https") && port == 443;
            if (!isDefaultHttp && !isDefaultHttps) {
                portPart = ":" + port;
            }
        }

        String path = (uri.getRawPath() == null || uri.getRawPath().isBlank()) ? "" : uri.getRawPath();
        String query = (uri.getRawQuery() == null) ? "" : "?" + uri.getRawQuery();
        // drop fragment
        // normalize: scheme://host[:port][path][?query]
        return lowerScheme + "://" + lowerHost + portPart + path + query;
    }
}

