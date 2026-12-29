/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.Response;

/** Stands in for a radiusward server's management port. */
@Path("/")
public class FakeServer {

    @GET
    @Path("/virtual-servers")
    public Response virtualServers(@HeaderParam("Authorization") String auth) {
        return answer(auth, "{\"virtualServers\":[\"default\",\"guests\"]}");
    }

    @GET
    @Path("/virtual-servers/{name}")
    public Response virtualServer(@PathParam("name") String name, @HeaderParam("Authorization") String auth) {
        return name.equals("guests") ? answer(auth, "{\"name\":\"guests\"}") : Response.status(404).build();
    }

    private static Response answer(String auth, String json) {
        return "Bearer test-token-of-16-characters".equals(auth) ? Response.ok(json).build() : Response.status(401).build();
    }
}
