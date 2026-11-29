package com.ncc.timesheet.entity;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "permissions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @SuperBuilder
public class Permission extends BaseEntity {
    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Column(name = "display_name", length = 200)
    private String displayName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    private Permission parent;

    @OneToMany(mappedBy = "parent")
    @Builder.Default
    private List<Permission> children = new ArrayList<>();

    @Column(name = "multi_tenancy_sides")
    private Integer multiTenancySides;

    @Column(name = "is_configuration")
    private Boolean isConfiguration;
}
