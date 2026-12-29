/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common.api;

import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * The virtual servers on a radiusward server's management port. Configure {@code quarkus.rest-client.radiusward.url} and
 * {@code radiusward.config.token}, the server's {@code config.api.token}.
 */
@RegisterRestClient(configKey = "radiusward")
@Produces(MediaType.APPLICATION_JSON)
public interface RadiuswardApi {

    /**
     * The RADIUS server's virtual servers (ADR 0074): ports, their state, requests, NAS entries by name; {@code
     * config.api.token} on the server, {@code radiusward.config.token} here.
     */
    @GET
    @Path("/virtual-servers")
    @ClientHeaderParam(name = "Authorization", value = "Bearer ${radiusward.config.token}")
    String virtualServers();

    /** One virtual server, as in {@link #virtualServers()}; 404 when there is none of that name. */
    @GET
    @Path("/virtual-servers/{name}")
    @ClientHeaderParam(name = "Authorization", value = "Bearer ${radiusward.config.token}")
    String virtualServer(@PathParam("name") String name);
}
