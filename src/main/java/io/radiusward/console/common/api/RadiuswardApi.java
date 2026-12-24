/*
 * Copyright 2026 The radiusward Authors
 * SPDX-License-Identifier: Apache-2.0
 */
package io.radiusward.console.common.api;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.annotation.ClientHeaderParam;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

/**
 * The HTTP API on a radiusward server's management port, as it exists today: health, readiness, state, and Disconnect
 * and CoA by user ({@code coa.api.token} on the server), its virtual servers ({@code config.api.token}). Configure
 * {@code quarkus.rest-client.radiusward.url}, {@code radiusward.api.token} and {@code radiusward.config.token}.
 */
@RegisterRestClient(configKey = "radiusward")
@Produces(MediaType.APPLICATION_JSON)
public interface RadiuswardApi {

    @GET
    @Path("/health")
    Response health();

    @GET
    @Path("/ready")
    Response ready();

    @GET
    @Path("/state")
    String state();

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

    /** Disconnects every session of {@code user}. */
    @POST
    @Path("/coa/disconnect")
    @ClientHeaderParam(name = "Authorization", value = "Bearer ${radiusward.api.token}")
    String disconnect(@QueryParam("user") String user);

    /** Sends a CoA with {@code attributes} ({@code Name = value}, one per line) to every session of {@code user}. */
    @POST
    @Path("/coa/update")
    @Consumes(MediaType.TEXT_PLAIN)
    @ClientHeaderParam(name = "Authorization", value = "Bearer ${radiusward.api.token}")
    String update(@QueryParam("user") String user, String attributes);
}
