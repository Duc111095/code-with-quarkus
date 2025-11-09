package org.acme.controller;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import org.acme.response.ResponseObject;
import org.acme.service.Device;
import org.acme.service.DeviceService;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Path("/devices")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "device", description = "Device Operations")
@AllArgsConstructor
@Slf4j
public class DeviceController {

	@Inject
	DeviceService deviceService;
	
	@GET
	@APIResponse(
			responseCode = "200",
			description = "Get All Devices",
			content = @Content(
					mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(type = SchemaType.ARRAY, implementation = Device.class)))
	@APIResponse(
			responseCode = "400",
			description = "DB may be not connectied",
			content = @Content(mediaType = MediaType.APPLICATION_JSON))
	public Response getAll() {
		ResponseObject responseObject = new ResponseObject();
		try {
			List<Device> data = deviceService.findAll();
			responseObject.getSuccess(data);
			return Response.ok(responseObject).build();
		} catch (Exception ex) {
			log.error("Failed to get all data", ex);
			responseObject.getFailed();
			return Response.serverError().entity(responseObject).build();
		}
	}
	
	@GET
	@Path("/getById/{id}")
	@APIResponse(
			responseCode = "200",
			description = "Get Device by Id",
			content = @Content(
					mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(type = SchemaType.OBJECT, implementation = Device.class)
			)
	)
	@APIResponse(
			responseCode = "404",
			description = "DB may be not connected",
			content = @Content(mediaType = MediaType.APPLICATION_JSON)
	)
	public Response getById(@Parameter(name = "id", required = true) @PathParam("id") Integer deviceId) {
		ResponseObject responseObject = new ResponseObject();
		try {
			Optional<Device> data = deviceService.findById(deviceId);
			responseObject.getSuccess(data);
			return Response.ok(responseObject).build();
		} catch (Exception e) {
			log.info("Failed to get data by id", e);
			responseObject.getFailed();
			return Response.serverError().entity(responseObject).build();
		}
	}
	
	@GET
	@Path("/getByMac/{macAddress}")
	@APIResponse(
			responseCode = "200",
			description = "Get Device by Id",
			content = @Content(
					mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(type = SchemaType.OBJECT, implementation = Device.class)
			)
	)
	@APIResponse(
			responseCode = "404",
			description = "Device does not exist for Mac Address",
			content = @Content(mediaType = MediaType.APPLICATION_JSON)
	)
	public Response getByMac(@Parameter(name = "macAddress", required = true) @PathParam("macAddress") String deviceMacAddress) {
		ResponseObject responseObject = new ResponseObject();
		try {
			Optional<Device> data = deviceService.findByMac(deviceMacAddress);
			responseObject.createSuccess(data);
			return Response.ok(responseObject).build();
		} catch (Exception ex) {
			log.error("Failed to get data by id", ex);
			responseObject.createFailed();
			return Response.serverError().entity(responseObject).build();
		}
	}
	
	@POST
	@APIResponse(
			responseCode = "201",
			description = "Device Created",
			content = @Content(
					mediaType = MediaType.APPLICATION_JSON,
					schema = @Schema(type = SchemaType.OBJECT, implementation = Device.class)
			)
	)
	@APIResponse(
			responseCode = "409",
			description = "Invalid Device",
			content = @Content(mediaType = MediaType.APPLICATION_JSON)
	)
	public Response post(@NotNull @Valid Device device, @Context UriInfo uriInfo) {
		ResponseObject responseObject = new ResponseObject();
		try {
			deviceService.validateAddress(device);
			deviceService.save(device);
			responseObject.createSuccess(device);
			URI uri = uriInfo.getAbsolutePathBuilder().path(Integer.toString(device.getId())).build();
			return Response.created(uri).entity(responseObject).build();
		} catch (Exception e) {
			log.error("Failed to get data by id", e);
			responseObject.createFailed();
			return Response.serverError().entity(responseObject).build();
		}
	}
	

    @PUT
    @APIResponse(
            responseCode = "204",
            description = "Device updated",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.OBJECT, implementation = Device.class)
            )
    )
    @APIResponse(
            responseCode = "409",
            description = "Invalid Device",
            content = @Content(mediaType = MediaType.APPLICATION_JSON)
    )
    public Response put( @NotNull @Valid Device device) {
        ResponseObject responseObject = new ResponseObject();
        try {
            deviceService.validateUpdate(device);
            deviceService.update(device);
            responseObject.updateSuccess(device);
            return Response.ok(responseObject).build();
        } catch (Exception e) {
            log.error("Failed to get data by id", e);
            responseObject.updateFailed();
            return Response.serverError().entity(responseObject).build();
        }
    }

    @DELETE
    @APIResponse(
            responseCode = "204",
            description = "Delete All Devices",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = Device.class)
            )
    )
    @APIResponse(
            responseCode = "500",
            description = "DB may be not connected",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(type = SchemaType.ARRAY, implementation = Device.class)
            )
    )
    public Response deleteAll() {
        ResponseObject responseObject = new ResponseObject();
        try {
            deviceService.deleteAll();
            return Response.ok(responseObject).build();
        } catch (Exception e) {
            log.error("Failed to get data by id", e);
            responseObject.deleteFailed();
            return Response.serverError().entity(responseObject).build();
        }
    }
}
