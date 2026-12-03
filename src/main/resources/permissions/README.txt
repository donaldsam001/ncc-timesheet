Role permission JSON files

Each file uses the same nested permission-tree schema as admin-permissions.json:
name, multiTenancySides, displayName, isConfiguration, childrens.

For non-SUPER_ADMIN roles, only assigned permission leaves and the ancestor
nodes required to preserve the original hierarchy are included.
SUPER_ADMIN contains the complete master permission catalog.

These are permission configuration files, not role-to-user assignments.
