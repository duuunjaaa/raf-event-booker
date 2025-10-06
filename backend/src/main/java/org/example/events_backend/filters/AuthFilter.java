package org.example.events_backend.filters;

import org.example.events_backend.resources.UserResource;
import org.example.events_backend.services.UserService;

import javax.inject.Inject;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.List;

@Provider
public class AuthFilter implements ContainerRequestFilter {
    @Inject
    UserService userService;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        System.out.println("==> AuthFilter: path = " + requestContext.getUriInfo().getPath());
        System.out.println("==> Token header = " + requestContext.getHeaderString("Authorization"));

        if (!this.isAuthRequired(requestContext)) {
            return;
        }
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            return; // pusti preflight da prođe bez Auth-a
        }
        System.out.println("Auth required for path = " + requestContext.getUriInfo().getPath());

        try {
            String token = requestContext.getHeaderString("Authorization");

            if(token != null && token.startsWith("Bearer ")) {
                token = token.replace("Bearer ", "");
            }
            System.out.println("==> Clean token = " + token);
            boolean authorized = this.userService.isAuthorized(token);
            System.out.println("==> isAuthorized? " + authorized);

            if (!this.userService.isAuthorized(token)) {
                requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
            }

            // dodatno: ako se radi o UserResource, admin check
            List<Object> matchedResources = requestContext.getUriInfo().getMatchedResources();
            for (Object matchedResource : matchedResources) {
                if (matchedResource instanceof UserResource) {
                    String role = this.userService.extractRole(token);
                    System.out.println("==> role = " + role);
                    if (!role.equalsIgnoreCase("ADMIN")) {
                        requestContext.abortWith(Response.status(Response.Status.FORBIDDEN).build());
                        return;
                    }
                }
            }
        } catch (Exception exception) {
            requestContext.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }

    private boolean isAuthRequired(ContainerRequestContext req) {
        String path = req.getUriInfo().getPath();
        String method = req.getMethod();

        // login je javno dostupan
        if (path.contains("login")) {
            return false;
        }

        // CATEGORY RESOURCE
        if (path.startsWith("categories")) {
            // GET /categories ili GET /categories/all su javni
            if ("GET".equals(method) && (path.equals("categories") || path.equals("categories/all"))) {
                return false;
            }
            return true; // (POST/PUT/DELETE) zahteva login
        }

        // EVENT RESOURCE
        if (path.startsWith("events")) {
            if ("POST".equals(method) || "PUT".equals(method) || "DELETE".equals(method)) {
                return true;
            }
            return false; // sve ostalo javno
        }

        // USER RESOURCE
        if (path.startsWith("users")) {
            return true;
        }

        return false;
    }
}
