package org.example.events_backend.resources;

import org.example.events_backend.entities.Category;
import org.example.events_backend.services.CategoryService;

import javax.inject.Inject;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Path("/categories")
public class CategoryResource {
    @Inject
    private CategoryService categoryService;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Path("/all")
    public Response getAllCategories() {
        try {
            List<Category> categories = categoryService.getAllCategories();
            Map<String, Object> response = new HashMap<>();
            response.put("categories", categories);
            //return Response.ok(categories).build();
            return Response.ok(response).build();
        } catch (SQLException e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR).entity(e.getMessage()).build();
        }
    }

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllCategories(@QueryParam("page") @DefaultValue("1") int page,
                                 @QueryParam("size") @DefaultValue("10") int size) {
        List<Category> categories = categoryService.getCategoriesPaged(page, size);
        int totalCount = categoryService.countCategories(); // metoda koja radi SELECT COUNT(*)
        int totalPages = (int) Math.ceil((double) totalCount / size);

        Map<String, Object> response = new HashMap<>();
        response.put("categories", categories);
        response.put("totalPages", totalPages);

        return Response.ok(response).build();
    }



    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    public Response createCategory(Category category) {
        try {
            this.categoryService.addCategory(category);
            return Response.status(Response.Status.CREATED).build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @PUT
    @Path("/{category_name}")
    @Consumes(MediaType.APPLICATION_JSON)
    //@Produces(MediaType.APPLICATION_JSON)
    public Response editCategory(@PathParam("category_name") String category_name, Category category) {
        try {
            category.setCategoryName(category_name);
            categoryService.editCategory(category);
            return Response.ok().build();
        } catch (SQLException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @GET
    @Path("/{category_name}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCategory(@PathParam("category_name") String categoryName) {
        try{
            Category category = this.categoryService.getCategoryByCategoryName(categoryName);
            return Response.ok(category).build();
        }
        catch (SQLException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity(e.getMessage()).build();
        }
    }

    @DELETE
    @Path("/{name}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response deleteCategory(@PathParam("name") String name) {
        boolean deleted = categoryService.deleteCategoryByName(name);
        if (deleted) {
            return Response.ok("{\"message\":\"Category deleted\"}").build();
        } else {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity("{\"error\":\"Category not found or could not be deleted because events with this category already exist\"}")
                    .build();
        }
    }


}
