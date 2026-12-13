package com.playverse.web;

import java.util.Map;

/**
 * Handles /api/{game}/games[/{id}[/{action}]].
 * The server takes care of routing; a controller only implements its three operations.
 */
public interface Controller {
    Map<String, Object> create(Map<String, Object> body) throws Exception;
    Map<String, Object> find(String id) throws Exception;
    /** Name of the POST action, e.g. "moves". */
    String actionName();
    Map<String, Object> act(String id, Map<String, Object> body) throws Exception;
}
