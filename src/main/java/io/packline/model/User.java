package io.packline.model;

import io.packline.enums.Role;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class User {
    @Id
    private String id;
    private String name;
    private String username;
    private String password;
    private Role role;
    private int baseWeightLimitGrams;
    private int maxResupplyGapKm;

    private static final int BASE_WEIGHT_LIMIT_GRAMS_DEFAULT = 9000;
    private static final int MAX_RESUPPLY_GAP_KM_DEFAULT = 120;

    public User(String name, String username, String password, Role role) {
        this.name = name;
        this.username = username;
        this.password = password;
        this.role = role;
        this.baseWeightLimitGrams  = BASE_WEIGHT_LIMIT_GRAMS_DEFAULT ;
        this.maxResupplyGapKm  = MAX_RESUPPLY_GAP_KM_DEFAULT ;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public int getBaseWeightLimitGrams() {
        return baseWeightLimitGrams;
    }

    public void setBaseWeightLimitGrams(int baseWeightLimitGrams) {
        this.baseWeightLimitGrams = baseWeightLimitGrams;
    }

    public int getMaxResupplyGapKm() {
        return maxResupplyGapKm;
    }

    public void setMaxResupplyGapKm(int maxResupplyGapKm) {
        this.maxResupplyGapKm = maxResupplyGapKm;
    }
}
