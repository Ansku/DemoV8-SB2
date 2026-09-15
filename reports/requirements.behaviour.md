# Vaadin 8 demo application with Spring Boot 2 — Behavioural Spec Draft (recovered)

**Provenance.** Mined from the Vaadin 8 demo application with Spring Boot 2 source (code + git history) via the anamnesis requirements pipeline (`requirements.json`). This draft covers only the **functional behavioural slice** (`level == "functional"`): 228 of 2042 mined requirements. The remaining 1814 are non-behavioural (1547 mechanism, 146 infrastructure, 21 robustness) and are excluded.

**Endogenous taxonomy.** No reference specification is assumed. The 15 organising constructs below were derived *endogenously* from the mine itself: carrier class/entity names plus semantic clustering of the claims into the domain's own vocabulary (`Authentication & Session Management`, `Authorization & Access Control`, `Product Catalogue Management`, `Category Management`, `Product Search & Filtering`, `User Account Management`, ...).

**Channels.** Each behaviour is tagged with its observable output channel: _primary_ (the raison d'être output — rendered document / HTTP response / view / redirect), _diagnostic_ (validation errors/messages), _status_ (exit/HTTP status code or return-value contract), or _effect_ (DB/persistence write — a world-mutation the transform-`Output` model cannot express). Failure boundaries are suffixed `_[recover]_` / `_[report]_` / `_[assume]_`; plain happy-path behaviours carry no suffix.

**What this is / caveats.** A *draft* recovered by clustering mined claims, not a hand-authored spec. Semantics were compared, not predicate tokens; faithfulness of the underlying mine is assumed. The `effect` channel is a deliberate extension beyond the transform (`f: Input → Output`) model — it marks behaviours whose real observable is a persistence side-effect. Near-identical claims were deduped within each construct (228 functional claims → 224 behaviour bullets).

## Derived taxonomy

- **Authentication & Session Management** (18) — Establishing user sessions, verifying credentials, retrieving current user identity, and managing authentication context across request boundaries
- **Authorization & Access Control** (27) — Role-based visibility and access restrictions for UI elements and views, including admin-only features and self-operation guards
- **Product Catalogue Management** (11) — Creating, reading, updating, and deleting products; managing product attributes, categories, and persistence across mock and database modes
- **Category Management** (24) — Creating, editing, and deleting product categories; maintaining category-product relationships and handling cascade operations
- **Product Search & Filtering** (19) — Filtering products by name, price range, stock level, and availability; handling invalid inputs and maintaining filter state across data source changes
- **User Account Management** (25) — Creating, retrieving, updating, and deleting user accounts; managing usernames, roles, and preventing self-modification operations
- **Draft Persistence & Recovery** (21) — Auto-saving incomplete product edits, restoring drafts on dialog reopen, cleaning up orphaned drafts, and handling draft-category dependencies
- **Message Broadcasting** (9) — Admin-editable message of the day functionality with persistence, retrieval, and broadcast to all connected user sessions
- **Input Validation & Sanitization** (34) — Enforcing length constraints, rejecting duplicates, normalizing invalid inputs, and stripping XSS vectors from HTML content
- **Data Source Toggle** (4) — Switching between mock dataset and database persistence modes while preserving filter state and re-applying active filters
- **Product Dialog Operations** (5) — Modal dialogs for adding new products or editing existing ones with field pre-population, validation, and draft integration
- **Category Dialog Operations** (6) — Modal dialogs for adding or editing categories with validation, mode-specific titles, and field pre-population
- **View Navigation & Layout** (11) — Main view structure, navigation bar elements, role-based button visibility, and view rebuilding on permission changes
- **Product Visualization** (8) — Pie chart rendering of product distribution by category, updating dynamically based on active filters and dataset changes
- **Security Configuration** (2) — Permit-all request authorization without CSRF validation (insecure baseline configuration)

## Authentication & Session Management

_Establishing user sessions, verifying credentials, retrieving current user identity, and managing authentication context across request boundaries_

- _(primary)_ Retrieve authentication from SecurityContextHolder when VaadinSession is unavailable. _[recover]_
- _(primary)_ Return null when no session or authentication is established. _[recover]_
- _(primary)_ Return null when username is null. _[recover]_
- _(primary)_ Return trimmed username string for authenticated non-guest users with valid usernames.
- _(primary)_ Provide current authenticated username or fallback to GUEST_USER_ID. _[recover]_
- _(status)_ Preserve existing authentication in security context when Vaadin session is absent.
- _(status)_ Determine whether user has authenticated session.
- _(status)_ Return false and log a warning when the stored password hash is null or empty. _[recover]_
- _(status)_ Return false and log a warning when password verification fails against the stored hash. _[recover]_
- _(status)_ Return true when the provided password matches the stored hash.
- _(status)_ Reject authentication attempt when the username does not exist in the database. _[report]_
- _(status)_ Reject authentication when the provided password does not match the stored password for an existing user. _[report]_
- _(effect)_ Verify user credentials via username lookup and password verification, then establish a session. _[report]_
- _(primary)_ Format user display text as 'User: {username} ({role})' with guest fallback for missing credentials. _[recover]_
- _(effect)_ Store the authentication object in SecurityContextHolder.
- _(status)_ Reject authentication by returning false when the stored password hash is empty. _[report]_
- _(effect)_ Verify user credentials by matching the provided password against the encoded hash and establish a session.
- _(effect)_ Verify username and password credentials and establish a session when the login popup is open.

## Authorization & Access Control

_Role-based visibility and access restrictions for UI elements and views, including admin-only features and self-operation guards_

- _(primary)_ Show admin-edit button when user is authenticated and has admin role.
- _(primary)_ Show add-product button only when user is authenticated.
- _(status)_ Deny access to user management view when user lacks admin role. _[report]_
- _(primary)_ Hide admin-edit button after session is invalidated.
- _(diagnostic)_ Display administrator required message when user lacks admin role. _[report]_
- _(primary)_ Restrict message edit capability to Admin or Super roles.
- _(primary)_ Hide users button in navigation bar when user has role USER.
- _(primary)_ Hide add category button when user is logged out or has guest role.
- _(primary)_ Hide edit category button when authenticated user lacks admin role.
- _(primary)_ Show edit category button when category is selected and user has admin role.
- _(primary)_ Hide add product button when user is not authenticated.
- _(primary)_ Hide edit product button when authenticated user has role USER and product is selected.
- _(primary)_ Hide edit product button when user is logged out or has guest role.
- _(primary)_ Hide edit product button when user lacks admin role even with item selected.
- _(diagnostic)_ Display access denied label to unauthenticated guest users. _[report]_
- _(status)_ Deny access to user management view when user role changes from admin to non-admin during active session. _[report]_
- _(status)_ Prevent user from changing their own role. _[report]_
- _(primary)_ Rebuild view to show access-denied when user role is revoked during active session. _[report]_
- _(diagnostic)_ Show access denied notification when non-admin user attempts deletion. _[report]_
- _(primary)_ Show the Add Category button to authenticated users with USER role when the mock dataset is active.
- _(primary)_ Show the edit category button when the authenticated user has ADMIN role.
- _(primary)_ Keep the edit category button visible after switching accordion tabs when the user has ADMIN role.
- _(primary)_ Enable the role change ComboBox for users other than the current user.
- _(primary)_ Disable the delete button to prevent a user from deleting their own account.
- _(primary)_ Disable the delete button for the current user to prevent self-deletion.
- _(status)_ Never invoke user removal for the current user when interacting with their own user row.
- _(effect)_ Prevent current user from updating their own role.

## Product Catalogue Management

_Creating, reading, updating, and deleting products; managing product attributes, categories, and persistence across mock and database modes_

- _(diagnostic)_ Require non-null category ID. _[assume]_
- _(diagnostic)_ Reject null product parameter with NullPointerException during update. _[report]_
- _(effect)_ Delete product from catalogue when product exists in repository.
- _(primary)_ Return a map keyed by entity class containing lists of all products and categories.
- _(effect)_ Persist product with resolved categories to database when database dataset is active.
- _(primary)_ Retrieve all products from the catalogue.
- _(primary)_ Return empty collection when no category IDs are provided. _[recover]_
- _(effect)_ Update existing product details in database.
- _(effect)_ Update existing product details in mock data.
- _(status)_ Maintain grid size unchanged when updating existing product.
- _(primary)_ Return null when product with given identifier does not exist. _[recover]_

## Category Management

_Creating, editing, and deleting product categories; maintaining category-product relationships and handling cascade operations_

- _(status)_ Reject duplicate category name for new category and throw IllegalArgumentException. _[report]_
- _(diagnostic)_ Require category name to be at least 5 characters. _[assume]_
- _(diagnostic)_ Reject null category name with exception. _[report]_
- _(primary)_ Return null when name parameter is null. _[assume]_
- _(primary)_ Return null when no category matches the given name. _[recover]_
- _(primary)_ Return the category whose name equals the given name.
- _(effect)_ Preserve entity ID and version fields when updating an existing category.
- _(effect)_ Remove category reference from all drafts before deleting the category.
- _(effect)_ Persist new category to database when database dataset is active.
- _(primary)_ Add new category to accordion UI without persisting to database when mock dataset is active.
- _(effect)_ Delete category entity from database.
- _(effect)_ Remove the deleted category from all products that reference it.
- _(effect)_ Delete category without modifying products when category has no references.
- _(effect)_ Do not persist unrelated products during category deletion.
- _(effect)_ Silently succeed when attempting to delete a non-existent category. _[recover]_
- _(effect)_ Allow updating a category with the same name when the ID matches an existing category.
- _(diagnostic)_ Reject update of non-existent category with exception indicating category ID not found. _[report]_
- _(effect)_ Persist category changes to the active data source.
- _(primary)_ Return the existing category instance with updated name, not the passed-in instance.
- _(effect)_ Persist category edits to database when database data source is active.
- _(primary)_ Retrieve category by exact name match.
- _(primary)_ Select the first category by default when the category view loads.
- _(primary)_ Return only categories that exist in the repository, filtering out missing category IDs. _[recover]_
- _(effect)_ Remove category reference from all draft products that reference it before deleting the category.

## Product Search & Filtering

_Filtering products by name, price range, stock level, and availability; handling invalid inputs and maintaining filter state across data source changes_

- _(primary)_ Show all products when price input is non-numeric. _[recover]_
- _(primary)_ Show all products when price input is negative. _[recover]_
- _(primary)_ Ignore negative stock input and show all products. _[recover]_
- _(primary)_ Return all products when minimum stock filter is set to zero.
- _(primary)_ Reset all active filters and display all products when clearing filters.
- _(primary)_ Return empty result set when filter criteria specify conflicting conditions. _[recover]_
- _(primary)_ Return only products where name contains the given substring AND price is greater than or equal to the minimum threshold.
- _(primary)_ Treat whitespace-only name input as no filter and return all products. _[recover]_
- _(primary)_ Include products whose price exactly equals the maximum price threshold.
- _(primary)_ Include products whose price exactly equals the minimum price threshold.
- _(primary)_ Reject non-numeric stock input and return all products unfiltered. _[recover]_
- _(primary)_ Return products whose name contains the given substring.
- _(primary)_ Display all products when name filter is cleared.
- _(primary)_ Match product names case-insensitively when filtering.
- _(primary)_ Return empty collection when filter matches no products. _[recover]_
- _(primary)_ Include products with stock exactly equal to minimum threshold in filter results.
- _(status)_ Preserve active filter state when toggling data source back to original.
- _(primary)_ Reapply active filters to products after data source switch.
- _(primary)_ Filter products by name matching the specified value.

## User Account Management

_Creating, retrieving, updating, and deleting user accounts; managing usernames, roles, and preventing self-modification operations_

- _(diagnostic)_ Reject null password with NullPointerException. _[report]_
- _(diagnostic)_ Reject null or empty username with error message 'Username is required'. _[report]_
- _(diagnostic)_ Reject username shorter than 5 characters with error message 'Username must be at least 5 characters'. _[report]_
- _(diagnostic)_ Reject username longer than 20 characters with error message 'Username must be at most 20 characters'. _[report]_
- _(diagnostic)_ Reject duplicate username with error message 'Username is already in use'. _[report]_
- _(diagnostic)_ Accept username between 5 and 20 characters that is non-empty and not duplicate by returning null.
- _(primary)_ Return null when username parameter is null. _[assume]_
- _(primary)_ Return null when username is empty or whitespace-only after trimming. _[recover]_
- _(primary)_ Return null when user service is unavailable. _[recover]_
- _(primary)_ Return user entity when found by trimmed username.
- _(primary)_ Return null when no user is found by trimmed username. _[recover]_
- _(primary)_ Display grid of all users when current user has administrator role.
- _(primary)_ Retrieve and display the collection of users.
- _(effect)_ Register a new user account with the provided username and a default password.
- _(status)_ Return early without error when the username is null. _[recover]_
- _(effect)_ Remove a user account from the system when the actor has admin role and is not the target user.
- _(effect)_ Remove the user account from the system when the user exists and userId is valid.
- _(diagnostic)_ Reject null userId by throwing NullPointerException. _[report]_
- _(diagnostic)_ Reject deletion of a non-existent user by throwing IllegalArgumentException. _[report]_
- _(primary)_ Retrieve a collection of valid, non-empty, trimmed usernames from all users.
- _(primary)_ Retrieve user by username using exact case-sensitive match.
- _(effect)_ Persist user role change to database when administrator modifies another user.
- _(effect)_ Persist role change when user selects new role from dropdown for another user.
- _(primary)_ Retrieve user by primary key identifier.
- _(primary)_ Return null when user identifier does not exist. _[recover]_

## Draft Persistence & Recovery

_Auto-saving incomplete product edits, restoring drafts on dialog reopen, cleaning up orphaned drafts, and handling draft-category dependencies_

- _(primary)_ Retrieve previously saved draft and show restore dialog when draft exists for authenticated admin user.
- _(diagnostic)_ Require non-null categories. _[assume]_
- _(diagnostic)_ Reject null user parameter with exception. _[report]_
- _(status)_ Require non-null user parameter. _[assume]_
- _(primary)_ When multiple drafts exist for user, return the first draft and delete duplicates. _[recover]_
- _(primary)_ Retrieve saved draft and populate product dialog fields with draft values.
- _(primary)_ Return null when user has no saved draft. _[recover]_
- _(primary)_ Return the user's saved draft as a product.
- _(primary)_ Present modal dialog offering to restore or discard draft when session starts and draft exists.
- _(primary)_ When no draft exists, do not display the draft restoration dialog.
- _(effect)_ Remove the deleted category from all drafts that reference it.
- _(effect)_ When draft product is null, delete all existing drafts for the user and return null.
- _(effect)_ When draft product is non-null with valid product name, persist the draft and return the saved draft entity.
- _(status)_ Return null to skip saving when all draft fields are empty or default values.
- _(effect)_ Suppress draft auto-save when mock dataset is active.
- _(effect)_ Suppress draft save when product save operation completes successfully.
- _(primary)_ Load saved draft into dialog and open in edit mode when draft identifier exists.
- _(effect)_ Delete draft from database after loading it into dialog.
- _(effect)_ Skip saving message when editor is not open.
- _(effect)_ Persist unsaved product form state as draft when the browser closes or the user navigates away.
- _(primary)_ Display the newly saved message text in the label after saving in edit mode.

## Message Broadcasting

_Admin-editable message of the day functionality with persistence, retrieval, and broadcast to all connected user sessions_

- _(primary)_ Display latest admin message to all users viewing about page.
- _(effect)_ Persist admin note, broadcast to all connected UIs, and push update when user has administrator role.
- _(primary)_ Retrieve the most recent message ordered by timestamp descending.
- _(primary)_ Retrieve all messages from the repository.
- _(status)_ Return null without saving or broadcasting when editor is not visible.
- _(primary)_ Display the newly saved message text in the label.
- _(primary)_ Refresh displayed admin note when broadcast message is received.
- _(effect)_ Send real-time data change notifications to connected clients for products, categories, and users after cache refresh completes.
- _(effect)_ Register the category view to receive real-time data change broadcasts when the view attaches.

## Input Validation & Sanitization

_Enforcing length constraints, rejecting duplicates, normalizing invalid inputs, and stripping XSS vectors from HTML content_

- _(diagnostic)_ Reject category name shorter than 5 or longer than 40 characters with warning notification. _[report]_
- _(primary)_ Strip script elements and their content from input. _[recover]_
- _(primary)_ Substitute 'Draft product' when product name is null or shorter than 2 characters. _[recover]_
- _(primary)_ Truncate product name to 200 characters when length exceeds 200. _[recover]_
- _(primary)_ Allow caller to specify custom Safelist to permit specific HTML tags.
- _(effect)_ Strip script tags and their content from HTML input before persisting message. _[recover]_
- _(primary)_ Strip bold tag from HTML input by default and return plain text. _[recover]_
- _(primary)_ Strip iframe elements containing javascript: protocol URIs from HTML input. _[recover]_
- _(primary)_ Return empty string when sanitizing empty string input.
- _(primary)_ Remove onerror attributes from img tags in HTML input. _[recover]_
- _(primary)_ Strip anchor tags from HTML input and return only the text content. _[recover]_
- _(primary)_ Return null when sanitizing null input. _[assume]_
- _(primary)_ Remove onclick event handler attributes from HTML input. _[recover]_
- _(diagnostic)_ Require user parameter to be non-null. _[assume]_
- _(effect)_ Truncate product name to 200 characters maximum. _[recover]_
- _(diagnostic)_ Reject null message input with an exception stating message cannot be null. _[report]_
- _(diagnostic)_ Reject non-existent product ID with an exception stating product not found. _[report]_
- _(diagnostic)_ Reject deletion of non-existent product with an exception. _[report]_
- _(diagnostic)_ Require product ID to be non-null. _[assume]_
- _(diagnostic)_ Reject null product ID input with NullPointerException. _[report]_
- _(diagnostic)_ Reject null category parameter with NullPointerException. _[report]_
- _(diagnostic)_ Reject null user with NullPointerException. _[report]_
- _(diagnostic)_ Reject null raw password with NullPointerException. _[report]_
- _(diagnostic)_ Reject user update when username is already assigned to a different user. _[report]_
- _(diagnostic)_ Reject null source product in copy constructor. _[report]_
- _(diagnostic)_ Reject null product identifier. _[report]_
- _(diagnostic)_ Reject null category name parameter. _[report]_
- _(diagnostic)_ Reject null user identifier parameter. _[report]_
- _(primary)_ Add label with default value when required fields are empty. _[recover]_
- _(diagnostic)_ Reject empty category name and keep dialog open. _[report]_
- _(effect)_ Trim whitespace from text area input before saving. _[recover]_
- _(primary)_ Remove script tags from username values before rendering in the username column. _[recover]_
- _(status)_ Reject product retrieval when product identifier is null. _[report]_
- _(status)_ Reject operation when set argument is null. _[report]_

## Data Source Toggle

_Switching between mock dataset and database persistence modes while preserving filter state and re-applying active filters_

- _(status)_ Support toggling between mock data source and database data source for category operations.
- _(primary)_ Display database products in new view instance after data source was switched to database.
- _(primary)_ Switch between mock data with 3 categories and database data with 2 categories when the toggle button is clicked.
- _(primary)_ Restore the mock dataset state after toggling from mock to database and back to mock.

## Product Dialog Operations

_Modal dialogs for adding new products or editing existing ones with field pre-population, validation, and draft integration_

- _(primary)_ Display add product dialog with default field values when no existing product is provided.
- _(primary)_ When an existing product is provided, set dialog title to 'Edit Product' and populate form fields with product values.
- _(primary)_ Show the edit product button when a product is selected and the user has admin role.
- _(primary)_ Hide the edit product button when the grid selection is cleared.
- _(primary)_ Open a dialog with caption 'Edit Product' when a product is selected and the user has admin role.

## Category Dialog Operations

_Modal dialogs for adding or editing categories with validation, mode-specific titles, and field pre-population_

- _(diagnostic)_ Reject null or whitespace category name with warning notification. _[report]_
- _(status)_ Keep dialog open and reject category name shorter than 5 characters. _[report]_
- _(primary)_ Display edit category dialog with title, pre-filled name field, and save button in edit mode when category exists.
- _(primary)_ Display add category dialog with title, empty name field, and save button in add mode when no category provided.
- _(primary)_ Open a dialog with caption 'Edit Category' when the user has admin role.
- _(primary)_ Keep the edited category selected in both the combo box and accordion after saving.

## View Navigation & Layout

_Main view structure, navigation bar elements, role-based button visibility, and view rebuilding on permission changes_

- _(effect)_ Discard tab and detail selections when user interacts with about page.
- _(status)_ Maintain selection on the edited category in accordion and combobox after save.
- _(primary)_ Display empty grid when user collection contains no entries.
- _(primary)_ Display all users in grid.
- _(primary)_ Add label displaying entered name and selected date.
- _(primary)_ Keep the edit button hidden when another admin user logs in during an active edit session.
- _(primary)_ Update the combo box value to 'Electronics' when the accordion tab at index 1 is clicked.
- _(primary)_ Hide the text area component with id 'admins-text-area' by default in the about view.
- _(primary)_ Render the about view with no margin.
- _(primary)_ Update the accordion to display the 'Garden' tab as selected when 'Garden' is selected in the combo box.
- _(primary)_ Present a date field with date format 'yyyy-MM-dd' in the hello view.

## Product Visualization

_Pie chart rendering of product distribution by category, updating dynamically based on active filters and dataset changes_

- _(primary)_ Update pie chart to display all product categories when filters are cleared.
- _(primary)_ Update pie chart to show single category when filtering by availability yields one matching product.
- _(primary)_ Display pie chart showing categories corresponding to filtered products.
- _(primary)_ Display updated category name in accordion tab caption.
- _(primary)_ Display updated product name in grid after save.
- _(primary)_ Show the details panel when a product grid item is clicked.
- _(primary)_ Update the pie chart to show category distribution for products matching the availability filter.
- _(primary)_ Display a pie chart with title 'Stock by Category' in the product view.

## Security Configuration

_Permit-all request authorization without CSRF validation (insecure baseline configuration)_

- _(effect)_ Permit all requests without authentication or role check.
- _(effect)_ Disable CSRF token validation for all requests.

## Persistence & side-effects (effect channel)

Cross-cutting catalogue of the **effect-channel** behaviours — DB/persistence writes and other world-mutations. These are the behaviours the transform-`Output` model **cannot express**: their observable is a change to the datastore or environment, not a returned value. 43 such behaviours were recovered (re-listed here across constructs).

- _(Authentication & Session Management)_ Verify user credentials via username lookup and password verification, then establish a session. _[report]_
- _(Authentication & Session Management)_ Store the authentication object in SecurityContextHolder.
- _(Authentication & Session Management)_ Verify user credentials by matching the provided password against the encoded hash and establish a session.
- _(Authentication & Session Management)_ Verify username and password credentials and establish a session when the login popup is open.
- _(Authorization & Access Control)_ Prevent current user from updating their own role.
- _(Product Catalogue Management)_ Delete product from catalogue when product exists in repository.
- _(Product Catalogue Management)_ Persist product with resolved categories to database when database dataset is active.
- _(Product Catalogue Management)_ Update existing product details in database.
- _(Product Catalogue Management)_ Update existing product details in mock data.
- _(Category Management)_ Preserve entity ID and version fields when updating an existing category.
- _(Category Management)_ Remove category reference from all drafts before deleting the category.
- _(Category Management)_ Persist new category to database when database dataset is active.
- _(Category Management)_ Delete category entity from database.
- _(Category Management)_ Remove the deleted category from all products that reference it.
- _(Category Management)_ Delete category without modifying products when category has no references.
- _(Category Management)_ Do not persist unrelated products during category deletion.
- _(Category Management)_ Silently succeed when attempting to delete a non-existent category. _[recover]_
- _(Category Management)_ Allow updating a category with the same name when the ID matches an existing category.
- _(Category Management)_ Persist category changes to the active data source.
- _(Category Management)_ Persist category edits to database when database data source is active.
- _(Category Management)_ Remove category reference from all draft products that reference it before deleting the category.
- _(User Account Management)_ Register a new user account with the provided username and a default password.
- _(User Account Management)_ Remove a user account from the system when the actor has admin role and is not the target user.
- _(User Account Management)_ Remove the user account from the system when the user exists and userId is valid.
- _(User Account Management)_ Persist user role change to database when administrator modifies another user.
- _(User Account Management)_ Persist role change when user selects new role from dropdown for another user.
- _(Draft Persistence & Recovery)_ Remove the deleted category from all drafts that reference it.
- _(Draft Persistence & Recovery)_ When draft product is null, delete all existing drafts for the user and return null.
- _(Draft Persistence & Recovery)_ When draft product is non-null with valid product name, persist the draft and return the saved draft entity.
- _(Draft Persistence & Recovery)_ Suppress draft auto-save when mock dataset is active.
- _(Draft Persistence & Recovery)_ Suppress draft save when product save operation completes successfully.
- _(Draft Persistence & Recovery)_ Delete draft from database after loading it into dialog.
- _(Draft Persistence & Recovery)_ Skip saving message when editor is not open.
- _(Draft Persistence & Recovery)_ Persist unsaved product form state as draft when the browser closes or the user navigates away.
- _(Message Broadcasting)_ Persist admin note, broadcast to all connected UIs, and push update when user has administrator role.
- _(Message Broadcasting)_ Send real-time data change notifications to connected clients for products, categories, and users after cache refresh completes.
- _(Message Broadcasting)_ Register the category view to receive real-time data change broadcasts when the view attaches.
- _(Input Validation & Sanitization)_ Strip script tags and their content from HTML input before persisting message. _[recover]_
- _(Input Validation & Sanitization)_ Truncate product name to 200 characters maximum. _[recover]_
- _(Input Validation & Sanitization)_ Trim whitespace from text area input before saving. _[recover]_
- _(View Navigation & Layout)_ Discard tab and detail selections when user interacts with about page.
- _(Security Configuration)_ Permit all requests without authentication or role check.
- _(Security Configuration)_ Disable CSRF token validation for all requests.

## Diagnostics & HTTP status

Behaviours whose observable is a validation diagnostic (a rejection/error signalled to the caller) or a status code, kept separate from the primary render/response contract.

- _(Authentication & Session Management · status)_ Preserve existing authentication in security context when Vaadin session is absent.
- _(Authentication & Session Management · status)_ Determine whether user has authenticated session.
- _(Authentication & Session Management · status)_ Return false and log a warning when the stored password hash is null or empty. _[recover]_
- _(Authentication & Session Management · status)_ Return false and log a warning when password verification fails against the stored hash. _[recover]_
- _(Authentication & Session Management · status)_ Return true when the provided password matches the stored hash.
- _(Authentication & Session Management · status)_ Reject authentication attempt when the username does not exist in the database. _[report]_
- _(Authentication & Session Management · status)_ Reject authentication when the provided password does not match the stored password for an existing user. _[report]_
- _(Authentication & Session Management · status)_ Reject authentication by returning false when the stored password hash is empty. _[report]_
- _(Authorization & Access Control · status)_ Deny access to user management view when user lacks admin role. _[report]_
- _(Authorization & Access Control · diagnostic)_ Display administrator required message when user lacks admin role. _[report]_
- _(Authorization & Access Control · diagnostic)_ Display access denied label to unauthenticated guest users. _[report]_
- _(Authorization & Access Control · status)_ Deny access to user management view when user role changes from admin to non-admin during active session. _[report]_
- _(Authorization & Access Control · status)_ Prevent user from changing their own role. _[report]_
- _(Authorization & Access Control · diagnostic)_ Show access denied notification when non-admin user attempts deletion. _[report]_
- _(Authorization & Access Control · status)_ Never invoke user removal for the current user when interacting with their own user row.
- _(Product Catalogue Management · diagnostic)_ Require non-null category ID. _[assume]_
- _(Product Catalogue Management · diagnostic)_ Reject null product parameter with NullPointerException during update. _[report]_
- _(Product Catalogue Management · status)_ Maintain grid size unchanged when updating existing product.
- _(Category Management · status)_ Reject duplicate category name for new category and throw IllegalArgumentException. _[report]_
- _(Category Management · diagnostic)_ Require category name to be at least 5 characters. _[assume]_
- _(Category Management · diagnostic)_ Reject null category name with exception. _[report]_
- _(Category Management · diagnostic)_ Reject update of non-existent category with exception indicating category ID not found. _[report]_
- _(Product Search & Filtering · status)_ Preserve active filter state when toggling data source back to original.
- _(User Account Management · diagnostic)_ Reject null password with NullPointerException. _[report]_
- _(User Account Management · diagnostic)_ Reject null or empty username with error message 'Username is required'. _[report]_
- _(User Account Management · diagnostic)_ Reject username shorter than 5 characters with error message 'Username must be at least 5 characters'. _[report]_
- _(User Account Management · diagnostic)_ Reject username longer than 20 characters with error message 'Username must be at most 20 characters'. _[report]_
- _(User Account Management · diagnostic)_ Reject duplicate username with error message 'Username is already in use'. _[report]_
- _(User Account Management · diagnostic)_ Accept username between 5 and 20 characters that is non-empty and not duplicate by returning null.
- _(User Account Management · status)_ Return early without error when the username is null. _[recover]_
- _(User Account Management · diagnostic)_ Reject null userId by throwing NullPointerException. _[report]_
- _(User Account Management · diagnostic)_ Reject deletion of a non-existent user by throwing IllegalArgumentException. _[report]_
- _(Draft Persistence & Recovery · diagnostic)_ Require non-null categories. _[assume]_
- _(Draft Persistence & Recovery · diagnostic)_ Reject null user parameter with exception. _[report]_
- _(Draft Persistence & Recovery · status)_ Require non-null user parameter. _[assume]_
- _(Draft Persistence & Recovery · status)_ Return null to skip saving when all draft fields are empty or default values.
- _(Message Broadcasting · status)_ Return null without saving or broadcasting when editor is not visible.
- _(Input Validation & Sanitization · diagnostic)_ Reject category name shorter than 5 or longer than 40 characters with warning notification. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Require user parameter to be non-null. _[assume]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null message input with an exception stating message cannot be null. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject non-existent product ID with an exception stating product not found. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject deletion of non-existent product with an exception. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Require product ID to be non-null. _[assume]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null product ID input with NullPointerException. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null category parameter with NullPointerException. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null user with NullPointerException. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null raw password with NullPointerException. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject user update when username is already assigned to a different user. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null source product in copy constructor. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null product identifier. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null category name parameter. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject null user identifier parameter. _[report]_
- _(Input Validation & Sanitization · diagnostic)_ Reject empty category name and keep dialog open. _[report]_
- _(Input Validation & Sanitization · status)_ Reject product retrieval when product identifier is null. _[report]_
- _(Input Validation & Sanitization · status)_ Reject operation when set argument is null. _[report]_
- _(Data Source Toggle · status)_ Support toggling between mock data source and database data source for category operations.
- _(Category Dialog Operations · diagnostic)_ Reject null or whitespace category name with warning notification. _[report]_
- _(Category Dialog Operations · status)_ Keep dialog open and reject category name shorter than 5 characters. _[report]_
- _(View Navigation & Layout · status)_ Maintain selection on the edited category in accordion and combobox after save.

## Coverage

- **Behaviours:** 224 spec bullets (deduped from 228 functional claims).
- **Constructs:** 15 endogenously-derived domain constructs.
- **Dropped as non-behavioural:** 1814 requirements (1547 mechanism, 146 infrastructure, 21 robustness).
- **Functional-of-total:** 228 / 2042 (11.2%) mined requirements are behavioural.
- **Channel mix:** primary 122, effect 43, diagnostic 35, status 24.
- **Disposition mix:** none 135, report 41, assume 9, recover 39.
