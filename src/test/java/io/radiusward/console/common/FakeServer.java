/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.HeaderParam;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Response;

/** Stands in for a radiusward server's management port. */
@Path("/")
public class FakeServer {

    @GET
    @Path("/health")
    public Response health() {
        return Response.ok("{\"status\":\"UP\"}").build();
    }

    @POST
    @Path("/coa/disconnect")
    public Response disconnect(@QueryParam("user") String user, @HeaderParam("Authorization") String auth) {
        if (!"Bearer test-token-of-16-characters".equals(auth)) {
            return Response.status(401).build();
        }
        return Response.ok("{\"user\":\"" + user + "\",\"sent\":1}").build();
    }
}
