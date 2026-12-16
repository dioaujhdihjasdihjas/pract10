package com.example.flowershop;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties={
        "spring.datasource.url=jdbc:h2:mem:pr6-api;DB_CLOSE_DELAY=-1",
        "app.require-https=false",
        "app.jwt.secret=pr6-tests-only-signing-secret-32-bytes-minimum"})
@AutoConfigureMockMvc
class ApiIntegrationTests {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired JwtEncoder encoder;

    private String login(String username,String password) throws Exception {
        String body=mvc.perform(post("/api/auth/login").contentType("application/json")
                        .content("{\"username\":\""+username+"\",\"password\":\""+password+"\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andExpect(jsonPath("$.expiresIn").value(1800)).andReturn().getResponse().getContentAsString();
        return JsonPath.parse(body).read("$.accessToken",String.class);
    }
    private ResultActions send(String method,String path,String body,String token) throws Exception {
        var request=switch(method) {
            case "POST" -> post(path);
            case "PUT" -> put(path);
            case "DELETE" -> delete(path);
            default -> get(path);
        };
        if (token!=null) request.header("Authorization","Bearer "+token);
        if (body!=null) request.contentType("application/json").content(body);
        return mvc.perform(request);
    }
    private long create(String resource,String body,String token) throws Exception {
        String response=send("POST","/api/"+resource,body,token).andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.parse(response).read("$.id",Long.class);
    }
    private void readBoth(String resource,long id,String token) throws Exception {
        send("GET","/api/"+resource,null,token).andExpect(status().isOk());
        send("GET","/api/"+resource+"/"+id,null,token).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
    }
    private void remove(String resource,long id,String token) throws Exception {
        send("DELETE","/api/"+resource+"/"+id,null,token).andExpect(status().isNoContent());
        send("GET","/api/"+resource+"/"+id,null,token).andExpect(status().isNotFound());
    }

    @Test
    void databaseAndSwaggerMeetThePracticalContract() throws Exception {
        var tables=jdbc.queryForList("SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA='PUBLIC'",String.class)
                .stream().map(String::toLowerCase).toList();
        assertThat(tables).contains("products","categories","users","roles","carts","cart_items","orders","order_items","user_roles");
        String schema=mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.bearerFormat").value("JWT"))
                .andExpect(jsonPath("$.components.securitySchemes.basicAuth").doesNotExist())
                .andReturn().getResponse().getContentAsString();
        Map<String,Map<String,Object>> paths=JsonPath.parse(schema).read("$.paths");
        int documented=0;
        for (var path:paths.entrySet()) {
            for (var operation:path.getValue().entrySet()) {
                if (!Set.of("get","post","put","delete").contains(operation.getKey())) continue;
                Map<?,?> details=(Map<?,?>)operation.getValue();
                assertThat(details.get("summary")).as(path.getKey()+" "+operation.getKey()).isInstanceOf(String.class);
                assertThat((String)details.get("summary")).isNotBlank();
                assertThat((String)details.get("description")).isNotBlank();
                documented++;
            }
        }
        assertThat(documented).isEqualTo(44);
        for (String endpoint:List.of("/api/auth/login","/api/auth/register")) {
            Map<String,Map<String,Object>> responses=JsonPath.parse(schema).read("$.paths['"+endpoint+"'].post.responses");
            for (var response:responses.entrySet()) {
                if (!response.getKey().startsWith("4")) continue;
                Map<String,Map<String,Object>> content=(Map<String,Map<String,Object>>)response.getValue().get("content");
                for (var media:content.values()) {
                    assertThat(((Map<?,?>)media.get("schema")).get("$ref")).isEqualTo("#/components/schemas/ApiError");
                }
            }
        }
        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());
        mvc.perform(get("/images/products/tenderness.jpg")).andExpect(status().isOk());
    }

    @Test
    void jwtAuthenticatesAndRejectsBadCredentialsTokensAndRoles() throws Exception {
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"username\":\"admin\",\"password\":\"wrong\"}")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        send("GET","/api/users",null,login("admin","admin123")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist());
        send("GET","/api/users",null,login("manager","manager123")).andExpect(status().isForbidden());
        send("GET","/api/users",null,"not.a.valid-token").andExpect(status().isUnauthorized());
        Instant now=Instant.now();
        String expired=encoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),
                JwtClaimsSet.builder().issuer("flowershop-api").subject("admin").issuedAt(now.minusSeconds(600))
                        .expiresAt(now.minusSeconds(120)).claim("roles",List.of("ROLE_ADMIN")).build())).getTokenValue();
        send("GET","/api/users",null,expired).andExpect(status().isUnauthorized());
        mvc.perform(post("/api/auth/register").contentType("application/json")
                .content("{\"username\":\"jwt-customer\",\"email\":\"jwt@example.test\",\"password\":\"test-password\"}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.roles[*].name",contains("ROLE_USER")));
        String customer=login("jwt-customer","test-password");
        send("POST","/api/products","{}",customer).andExpect(status().isForbidden());
        send("POST","/api/orders/checkout?username=admin",null,customer).andExpect(status().isForbidden());
        send("POST","/api/orders/checkout",null,customer).andExpect(status().isBadRequest());
    }

    @Test
    void allEightEntitiesSupportCreateReadUpdateAndDelete() throws Exception {
        String token=login("admin","admin123");
        long category=create("categories","{\"name\":\"CRUD bouquets\"}",token);
        readBoth("categories",category,token);
        send("PUT","/api/categories/"+category,"{\"name\":\"CRUD bouquets updated\"}",token).andExpect(status().isOk());

        long role=create("roles","{\"name\":\"ROLE_CRUD_TEST\"}",token);
        readBoth("roles",role,token);
        send("PUT","/api/roles/"+role,"{\"name\":\"ROLE_CRUD_UPDATED\"}",token).andExpect(status().isOk());

        long user=create("users","{\"username\":\"crud-customer\",\"email\":\"crud@example.test\",\"password\":\"initial-password\",\"roleIds\":["+role+"]}",token);
        long owner=create("users","{\"username\":\"crud-owner\",\"email\":\"owner@example.test\",\"password\":\"initial-password\"}",token);
        readBoth("users",user,token);
        send("PUT","/api/users/"+user,"{\"username\":\"crud-customer\",\"email\":\"crud-new@example.test\",\"password\":\"changed-password\"}",token)
                .andExpect(status().isOk()).andExpect(jsonPath("$.password").doesNotExist());
        assertThat(login("crud-customer","changed-password")).isNotBlank();
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"username\":\"crud-customer\",\"password\":\"initial-password\"}")).andExpect(status().isUnauthorized());

        String productBody="{\"name\":\"CRUD roses\",\"description\":\"Bouquet for API test\",\"price\":100.00,\"quantity\":5,\"categoryId\":"+category+"}";
        long product=create("products",productBody,token);
        readBoth("products",product,token);
        send("PUT","/api/products/"+product,productBody.replace("100.00","120.00").replace("\"quantity\":5","\"quantity\":4"),token)
                .andExpect(status().isOk()).andExpect(jsonPath("$.price").value(120.00));

        long cart=create("carts","{\"userId\":"+user+"}",token);
        readBoth("carts",cart,token);
        send("PUT","/api/carts/"+cart,"{\"userId\":"+owner+"}",token).andExpect(status().isOk());

        String cartItemBody="{\"cartId\":"+cart+",\"productId\":"+product+",\"quantity\":1}";
        long cartItem=create("cart-items",cartItemBody,token);
        readBoth("cart-items",cartItem,token);
        send("PUT","/api/cart-items/"+cartItem,cartItemBody.replace("\"quantity\":1","\"quantity\":2"),token)
                .andExpect(status().isOk()).andExpect(jsonPath("$.subtotal").value(240.00));
        send("GET","/api/carts/"+cart,null,token).andExpect(jsonPath("$.total").value(240.00));

        long order=create("orders","{\"userId\":"+owner+",\"status\":\"NEW\"}",token);
        readBoth("orders",order,token);
        send("PUT","/api/orders/"+order,"{\"userId\":"+owner+",\"status\":\"PROCESSING\"}",token).andExpect(status().isOk());

        String orderItemBody="{\"orderId\":"+order+",\"productId\":"+product+",\"quantity\":2,\"price\":120.00}";
        long orderItem=create("order-items",orderItemBody,token);
        readBoth("order-items",orderItem,token);
        send("GET","/api/orders/"+order,null,token).andExpect(jsonPath("$.total").value(240.00));
        send("PUT","/api/order-items/"+orderItem,orderItemBody.replace("\"quantity\":2","\"quantity\":3").replace("120.00","100.00"),token)
                .andExpect(status().isOk());
        send("GET","/api/orders/"+order,null,token).andExpect(jsonPath("$.total").value(300.00));

        remove("order-items",orderItem,token);
        send("GET","/api/orders/"+order,null,token).andExpect(jsonPath("$.total").value(0.00));
        remove("cart-items",cartItem,token);
        send("GET","/api/carts/"+cart,null,token).andExpect(jsonPath("$.total").value(0.00));
        remove("orders",order,token); remove("carts",cart,token); remove("products",product,token);
        remove("users",user,token); remove("users",owner,token); remove("roles",role,token); remove("categories",category,token);
    }

    @Test
    void invalidDataAndDatabaseConflictsReturnClientErrors() throws Exception {
        String token=login("admin","admin123");
        send("POST","/api/products","{\"name\":\"Invalid\",\"description\":\"test\",\"price\":-1,\"quantity\":-2}",token)
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.details.categoryId").exists())
                .andExpect(jsonPath("$.details.price").exists()).andExpect(jsonPath("$.details.quantity").exists());
        send("POST","/api/products","{broken",token).andExpect(status().isBadRequest());
        send("GET","/api/products/not-a-number",null,token).andExpect(status().isBadRequest());
        send("GET","/api/products/-1",null,token).andExpect(status().isBadRequest());
        create("categories","{\"name\":\"Conflict category\"}",token);
        send("POST","/api/categories","{\"name\":\"Conflict category\"}",token).andExpect(status().isConflict());
        send("DELETE","/api/categories/1",null,token).andExpect(status().isConflict());
        send("PUT","/api/products/999999","{\"name\":\"Missing\",\"description\":\"test\",\"price\":100,\"quantity\":1,\"categoryId\":1}",token)
                .andExpect(status().isNotFound());
        send("POST","/api/cart-items","{\"cartId\":999999,\"productId\":1,\"quantity\":1}",token).andExpect(status().isNotFound());
        send("POST","/api/orders","{\"userId\":1,\"status\":\"INVALID\"}",token).andExpect(status().isBadRequest());
    }

    @Test
    void checkoutUsesTheCartAndUpdatesStock() throws Exception {
        String token=login("admin","admin123");
        long customer=create("users","{\"username\":\"checkout-api\",\"email\":\"checkout@example.test\",\"password\":\"checkout-password\"}",token);
        long cart=create("carts","{\"userId\":"+customer+"}",token);
        create("cart-items","{\"cartId\":"+cart+",\"productId\":1,\"quantity\":1}",token);
        String userToken=login("checkout-api","checkout-password");
        send("POST","/api/orders/checkout",null,userToken).andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(2490.00)).andExpect(jsonPath("$.items[0].quantity").value(1));
        send("GET","/api/carts/"+cart,null,token).andExpect(jsonPath("$.items").isEmpty());
        send("GET","/api/products/1",null,null).andExpect(jsonPath("$.quantity").value(11));
    }
}
