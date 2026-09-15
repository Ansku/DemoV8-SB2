# Recovered requirements — plain-language report

*System under study:* Vaadin 8 demo application with Spring Boot 2 — a product catalogue and user management web app with authentication, role-based access control, real-time push, and a draft/message system, built with Vaadin 8 UI components, Spring MVC, Spring Security, Spring Data JPA, and H2

**2042 requirements** — 87 corroborated · 1953 provisional · 2 open decision(s)
(349 behavioural · 1547 implementation)

> One line per recovered requirement, in plain language. *corroborated* = independent sources agree; *provisional* = single source. Requirements are grouped by area then capability; evidence, belief masses and provenance live in `requirements.gwt.md`.

## Open decisions

_Genuine disagreements between sources that should agree — a human must rule: pick the true current behaviour, or split into separate requirements if the alternatives are really distinct concerns. Each lists the leading interpretation and the competing alternative(s), belief-ranked._

- **R1** — UserIdMdcFilter processes a request → session.store_attribute — MDC userId is correctly set during request processing  _OPEN — needs decision · comment_
  - leading — session store attribute _(belief 1.89)_
  - vs — set mdc user id _(belief 1.38)_
  - vs — set mdc userid _(belief 1.38)_
- **R296** — user.list is invoked → transaction.begin_scope — method executes within read-only transactional boundary (@Transactional(readOnly=true))  _OPEN — needs decision · code, git_
  - leading — transaction begin scope _(belief 1.90)_
  - vs — delay 3 units; log users fetch all _(belief 1.90)_

## Capabilities (feature index)

> A cross-cutting view: each capability and how it behaves — the *how is X handled?* axis the structural sections below cannot give (a capability lives on several branches at once). A requirement may appear under several.

### raw HTML  (16 requirements · 8 behavioural)

- **R15** — user-supplied string is displayed in HTML content mode → sanitization.strip_html_tags — strips all HTML tags from input, keeping only plain text (default safelist is Safelist.none())  _provisional · code, comment, git_
- **R1412** — username-column ValueProvider receives User with HTML/script tags in username → vaadin.render_grid — username column sanitizes HTML in ValueProvider (removes <script> tags from rendered username)  _provisional · code, git_
- **R222** — admin user blurs text area after entering input containing script tags → validation.reject_input — sanitizes HTML input by stripping script tags and their content before persisting message  _provisional · code, git_
- **R226** — HTML input containing <b> bold tag → validation.reject_input — strips bold tag from HTML input by default (returns plain text without markup)  _provisional · code, git_
- **R227** — input contains iframe with javascript: protocol in src attribute → validation.reject_input — sanitization strips iframe elements with javascript: protocol URIs (XSS prevention)  _provisional · code, git_
- **R229** — HTML input contains <img> tag with onerror attribute → validation.reject_input — strips onerror attribute from img tags (XSS attack vector removed)  _provisional · code, git_
- **R230** — input contains HTML anchor tag with href attribute → validation.reject_input — strips HTML link tags from sanitized output, returning only text content  _provisional · code, git_
- **R234** — HTML input contains onclick attribute on div element → validation.reject_input — strips onclick event handler attribute from HTML (XSS protection)  _provisional · code, git_

### images  (2 requirements · 1 behavioural)

- **R229** — HTML input contains <img> tag with onerror attribute → validation.reject_input — strips onerror attribute from img tags (XSS attack vector removed)  _provisional · code, git_

### Internals  (40 requirements · 13 behavioural)

_Internal machinery bearing no user-facing capability._

- **R367** — view configuration supports data source toggle → supports toggling between mock data and database data for category operations  _provisional · code, comment_
- **R368** — editingCategory is not null (update mode) → category.update — preserves entity identity (ID and version) for optimistic locking during update  _provisional · code, git_
- **R369** — user edits a category name in a non-first accordion tab → ui.maintain_selection — after saving an edited category, the edited category remains selected in both the accordion and the combobox (does not jump to the first tab)  _provisional · code, git_
- **R373** — category exists and is referenced by drafts → draft.delete_category — removes category from all drafts that reference it before deleting the category  _provisional · code, git_
- **R466** — authenticated user adds a category via UI with DATABASE dataset → product.create — new category is persisted to database (caller observes category stored)  _provisional · code, git_
- **R467** — saving new category on mock dataset → product.create — new category is added to accordion UI without persisting to database (mock dataset behaviour)  _provisional · code, git_
- **R471** — user with USER role is logged in and DATABASE dataset is active → product.create — adding a product with selected categories persists the product to the database with categories resolved  _provisional · code, git_
- **R476** — deleteCategory called with a category ID → product.delete — removes category from catalogue (deletes category entity from database)  _provisional · code, git_
- **R477** — category is deleted via deleteCategory → product.delete — category is removed from all products that reference it  _provisional · code, git_
- **R472** — deleteProduct called with ID of non-existent product → validation.reject_input — rejects non-existent product ID with IllegalArgumentException stating product not found  _provisional · code, git_
- **R473** — product.delete called with non-existent product ID → product.delete — rejects deletion of non-existent product with IllegalArgumentException  _provisional · code, git_
- **R378** — user parameter is null → draft.restore rejects null user — requires non-null user parameter (documented contract via Objects.requireNonNull)  _provisional · code, git_
- **R380** — multiple drafts exist for user → draft.restore returns first draft and deletes duplicate drafts (data integrity correction)  _provisional · code, git_

### Infrastructure  (1496 requirements · 235 behavioural)

_Shared utilities and cross-cutting concerns used throughout._

- **R2** — user has admin role and is logged in → navigation.restrict_view — admin-edit button is visible to authenticated admin user  _corroborated · code, git_
- **R3** — user logs in → navigation.restrict_view — shows add-product button only when user is logged in  _provisional · code, git_
- **R14** — user lacks admin role → navigation.restrict_view — denies access to user management view for non-admin users  _provisional · code, comment, git_
- **R72** — user views About page → navigation.restrict_view — only Admin or Super roles can edit the message (edit capability restricted by role)  _provisional · code, comment_
- **R64** — user logs out (session invalidated) → navigation.restrict_view — admin-edit button is hidden after logout  _provisional · code, git_
- **R75** — user is logged out (LoginChangeEvent with isLoggedIn=false, role=GUEST) → navigation.restrict_view — Add Category button is hidden when user is logged out  _provisional · code, git_
- **R76** — user has non-admin role (USER) and is authenticated → navigation.restrict_view — edit category button is hidden for non-admin users  _provisional · code, git_
- **R77** — user has ADMIN role AND category selection exists → navigation.restrict_view — edit category button is visible (UI element access controlled by role)  _provisional · code, git_
- **R79** — user is logged in with USER role (non-admin) and a product is selected in the grid → navigation.restrict_view — edit product button is hidden for non-admin users when product is selected  _provisional · code, git_
- **R80** — user logs out (role becomes GUEST) → navigation.restrict_view — edit product button is hidden after logout  _provisional · code, git_
- **R81** — user is guest (not logged in) and a product grid item is selected → navigation.restrict_view — edit-product button is hidden when user lacks ADMIN role even with item selected  _provisional · code, git_
- **R82** — user is not logged in (guest access) → navigation.restrict_view — access denied label is displayed to guest users  _provisional · code, git_
- **R71** — UserManagementView displays user grid → navigation.restrict_view — admin-only view shows access-denied message to non-admin users (defense-in-depth)  _provisional · comment_
- **R244** — user attempts to access UserManagementView → navigation.restrict_view — restricts view access to administrators only (admin-only view)  _provisional · comment_
- **R245** — user accesses UserManagementView → navigation.restrict_view — only admin users can access user management; non-admin users see access-denied message  _provisional · comment_
- **R65** — user is non-admin (lacks admin role) → navigation.restrict_view — user sees access denied message mentioning administrator (view access is blocked)  _provisional · code, comment, git_
- **R73** — user has ROLE_USER authority (regular user) → navigation.restrict_view — users button exists in navigation bar but is hidden (not visible to regular users)  _provisional · code, git_
- **R74** — user has Guest role → navigation.restrict_view — users button exists in navigation bar but is hidden (not visible to Guest)  _provisional · code, git_
- **R78** — user is not authenticated (guest user) → navigation.restrict_view — Add Product button exists in the DOM but is hidden (not visible)  _provisional · code, git_
- **R84** — user role changes from ADMIN to USER mid-session → navigation.restrict_view — prevents access to user management view when role becomes non-admin  _provisional · code, git_
- **R242** — administrator accesses UserManagementView → user.list — displays grid of all users to administrators  _provisional · comment_
- **R243** — user has admin role → navigation.restrict_view — admin can edit the note (message of the day)  _provisional · comment_
- **R247** — user accessing UserManagementView without admin role → navigation.restrict_view — non-admin users are shown access-denied message (defense-in-depth)  _provisional · comment_
- **R248** — view displays categories → navigation.restrict_view — supports toggling between mock data and database data for category display  _provisional · comment_
- **R249** — user viewing About view → navigation.restrict_view — admins can edit the note; all users can view it (role-based access control)  _provisional · comment_
- **R325** — name filter set to 'Gadget' AND availability filter set to AVAILABLE → product.search — returns empty result set when filters specify conflicting criteria (no products match)  _corroborated · code, comment, git_
- **R328** — availability filter selects only products with AVAILABLE status (one product: Book A) → product.search — pie chart displays exactly one category (Books) corresponding to the single matching product  _corroborated · code, comment, git_
- **R340** — name filter set to 'Book' on MOCK data set → product.search — filters products by name, matching 2 products (Book A and Book C)  _corroborated · code, comment, git_
- **R324** — user applies multiple filters then clicks clear filters button → product.search — clearing filters resets all active filters and displays all products in the grid  _provisional · code, comment, git_
- **R326** — product name filter set to 'Book' AND minimum price filter set to '1' → product.search — returns only products matching both name substring 'Book' AND price >= 1 (Book A at 12.99 matches; Book C at 7.50 excluded by price)  _provisional · code, comment, git_
- **R330** — name filter receives whitespace-only input → product.search — whitespace-only name filter shows all products (no filtering applied)  _provisional · code, comment, git_
- **R332** — price filter set to value exactly matching a product price → product.search — price maximum filter is inclusive (products with price exactly equal to the maximum pass the filter)  _provisional · code, comment, git_
- **R335** — filtering products by minimum price where product price equals the filter threshold exactly → product.search — products with price exactly equal to the minimum price threshold are included in search results (boundary is inclusive)  _provisional · code, comment, git_
- **R338** — stock minimum filter receives invalid (non-numeric) input → validation.reject_input — invalid stock input is rejected and shows all products (no filtering applied)  _provisional · code, comment, git_
- **R790** — category name matches an existing category → product.search — retrieves category by exact name match, returning the matching category  _provisional · code_
- **R791** — category name does not match any existing category → product.search — returns null when no category matches the given name  _provisional · code_
- **R789** — category name parameter is null → product.search — rejects null category name (requires non-null parameter)  _provisional · code_
- **R792** — ProductView displays products with availability states → product.search — filter products by availability (AVAILABLE, COMING, DISCONTINUED)  _provisional · comment_
- **R794** — ProductView filtering logic operates on product data → product.search — filter products by category (Books, Electronics) in ProductView  _provisional · comment_
- **R797** — ProductView filtering logic operates on product data → product.search — filters products by price maximum constraint  _provisional · comment_
- **R798** — ProductView displays product catalogue with filtering → product.search — ProductView provides filtering logic over product catalogue (price, availability, stock, category)  _provisional · comment_
- **R22** — no VaadinSession present and no SecurityContext authentication set → session.establish — getAuthentication returns null when no session or authentication is established  _corroborated · code, comment, git_
- **R21** — VaadinSession is absent → session.establish — falls back to SecurityContextHolder to retrieve authentication when VaadinSession is unavailable  _provisional · code, comment, git_
- **R96** — username is null, empty after trimming, or equals GUEST_USER_ID → session.establish — returns null for guest users or invalid usernames (rejects unauthenticated/guest sessions)  _provisional · code, git_
- **R97** — valid authenticated username exists → session.establish — returns trimmed username string for authenticated non-guest users  _provisional · code, git_
- **R105** — retrieving current username → session.establish — provides current authenticated username or GUEST_USER_ID fallback  _provisional · code, git_
- **R106** — restoreSecurityContext called when SecurityContextHolder already has authentication and no VaadinSession exists → session.establish — preserves existing authentication without disturbing it (does not clear or replace existing auth)  _provisional · code, git_
- **R110** — admin user logs in and has a saved draft product → draft.restore — retrieves previously saved draft and shows restore dialog to user  _provisional · code, git_
- **R251** — authentication changes (login or logout events) → session.establish — persists authentication state across thread boundaries by storing in both thread-local and session-scoped contexts  _provisional · comment_
- **R253** — user accesses Vaadin UI without authentication → session.establish — treats anonymous users as 'Guest' (no login page or access control rules for UI)  _provisional · comment_
- **R254** — UserIdentity is instantiated → immutable identity for currently active UI/session  _provisional · comment_
- **R255** — Vaadin @Push is enabled and UI events arrive on WebSocket threads that do not carry Spring Security context from original HTTP session → session.establish — bridges Spring Security's thread-local SecurityContextHolder with Vaadin's session-scoped VaadinSession to make Authentication available on push threads  _provisional · comment_
- **R256** — user login or logout occurs → session.establish / session.invalidate — event fires when application login state changes (user logs in or out)  _provisional · comment_
- **R34** — input contains <script> tag with content → validation.reject_input — strips <script> elements and their content entirely (XSS protection)  _provisional · code, git_
- **R29** — category name length is outside the range [5, 40] characters → validation.reject_input — rejects category name shorter than 5 or longer than 40 characters with warning notification  _provisional · code, comment, git_
- **R31** — updateCategory called with a new category (id=null) whose name duplicates an existing category → validation.reject_input — rejects the duplicate name and throws IllegalArgumentException  _provisional · code, comment, git_
- **R32** — price filter receives invalid (non-numeric) input → validation.reject_input — invalid price input is rejected gracefully, showing all products instead of crashing or hiding results  _provisional · code, comment, git_
- **R33** — price filter receives negative numeric input → validation.reject_input — negative price input is ignored (treated as invalid) and all products are shown  _provisional · code, comment, git_
- **R219** — specific tags need to be allowed (e.g. <b>, <i>) → validation.reject_input — allows caller to specify custom Safelist to permit specific HTML tags  _provisional · code, comment_
- **R225** — stock minimum filter receives negative input value → validation.reject_input — negative stock input is ignored (treated as invalid) and all products are shown  _provisional · code, comment_
- **R190** — User copy constructor receives null argument → validation.reject_input — rejects null User argument with NullPointerException and message 'User to copy must not be null'  _provisional · code, git_
- **R200** — username is null or empty after trimming → validation.reject_input — rejects null or empty username with error message 'Username is required'  _provisional · code, git_
- **R201** — username length is less than 5 characters after trimming → validation.reject_input — rejects username shorter than 5 characters with error message 'Username must be at least 5 characters'  _provisional · code, git_
- **R202** — username length is greater than 20 characters after trimming → validation.reject_input — rejects username longer than 20 characters with error message 'Username must be at most 20 characters'  _provisional · code, git_
- **R203** — username already exists in the system (after trimming and length validation) → validation.reject_input — rejects duplicate username with error message 'Username is already in use'  _provisional · code, git_
- **R204** — username passes all validation checks (non-empty, 5-20 characters, not duplicate) → validation.reject_input — accepts valid username by returning null (no error message)  _provisional · code, git_
- **R223** — user attempts to add category with name shorter than 5 characters → validation.reject_input — category name must be at least 5 characters long; dialog remains open on validation failure  _provisional · code, git_
- **R232** — input is null → validation.reject_input — sanitizeHtml rejects null input by returning null (null contract)  _provisional · code, git_
- **R189** — setCategories receives null argument → validation.reject_input — requires non-null categories (enforced by @NotNull annotation contract)  _provisional · code, git_
- **R192** — draftProduct.productName is null or length < 2 → validation.reject_input — normalises invalid product name to 'Draft product' (min 2 chars required) [value 200 filled from code]  _provisional · code, git_
- **R193** — draftProduct.productName length > 200 → validation.reject_input — truncates product name to 200 characters (max 200 chars enforced)  _provisional · code, git_
- **R207** — category name input is null or contains only whitespace → validation.reject_input — rejects null or empty category name with warning notification  _provisional · code, git_
- **R220** — deleteCategory called with null ID argument → validation.reject_input — rejects null category ID (requires non-null)  _provisional · code, git_
- **R221** — updateProduct called with null argument → validation.reject_input — rejects null product parameter with NullPointerException  _provisional · code, git_
- **R222** — admin user blurs text area after entering input containing script tags → validation.reject_input — sanitizes HTML input by stripping script tags and their content before persisting message  _provisional · code, git_
- **R224** — category name input → validation.reject_input — category name must be at least 5 characters (entity constraint)  _provisional · code, git_
- **R226** — HTML input containing <b> bold tag → validation.reject_input — strips bold tag from HTML input by default (returns plain text without markup)  _provisional · code, git_
- **R227** — input contains iframe with javascript: protocol in src attribute → validation.reject_input — sanitization strips iframe elements with javascript: protocol URIs (XSS prevention)  _provisional · code, git_
- **R228** — input is empty string → validation.reject_input — sanitizeHtml returns empty string when given empty string  _provisional · code, git_
- **R229** — HTML input contains <img> tag with onerror attribute → validation.reject_input — strips onerror attribute from img tags (XSS attack vector removed)  _provisional · code, git_
- **R230** — input contains HTML anchor tag with href attribute → validation.reject_input — strips HTML link tags from sanitized output, returning only text content  _provisional · code, git_
- **R234** — HTML input contains onclick attribute on div element → validation.reject_input — strips onclick event handler attribute from HTML (XSS protection)  _provisional · code, git_
- **R1866** — full application context startup → application context starts successfully without wiring or configuration failures — catches problems that slice tests cannot detect  _provisional · code, comment_
- **R13** — any HTTP request to the application → user.authorize_role — all requests are permitted without authentication or role check  _provisional · code, comment, git_
- **R61** — any state-changing HTTP request → CSRF protection is disabled — requests are not validated for CSRF tokens  _provisional · code, git_
- **R608** — authenticating a user with correct password → user.authenticate — verifies user credentials (password matches encoded hash)  _provisional · code, comment_
- **R606** — setAuthentication called with an Authentication object → user.authenticate — stores authentication in SecurityContextHolder (fallback path ensures authentication is preserved)  _provisional · code, git_
- **R602** — user text is requested for display → user.authenticate — formats user display text as 'User: {username} ({role})' with guest fallbacks for missing credentials  _provisional · code, git_
- **R607** — user has empty stored password hash → user.authenticate — rejects authentication when stored hash is empty (returns false)  _provisional · code, git_
- **R609** — verifyPassword called with a user whose stored hash is null → user.authenticate — rejects authentication when stored password hash is null (returns false)  _provisional · code, git_
- **R1839** — listener is null → null listener parameter is accepted and ignored (no-op registration)  _provisional · code_
- **R1577** — exception occurs during category refresh → catches all exceptions and logs error (app_data_category_cache_refresh_failed) without propagating failure  _provisional · code, git_
- **R1578** — exception occurs during cache refresh → logs error and continues execution — refresh failure does not crash the application  _provisional · code, git_
- **R1579** — any exception occurs during user refresh → catches all exceptions and logs error — prevents refresh failure from propagating  _provisional · code, git_
- **R914** — checkbox is unchecked after being checked → ui.toggle_visibility — detail labels containing 'Dummy details for tab' are hidden again when checkbox is unchecked  _provisional · code, git_
- **R385** — no drafts exist for user → draft.restore returns null when user has no saved draft  _provisional · code, git_
- **R401** — admin user logs in to DATABASE dataset AND no draft exists for that user → draft.restore — does not restore draft (no dialog shown when no draft exists)  _provisional · code, git_
- **R726** — draft.restore is invoked for a product draft with non-null ID → draft.restore — retrieve previously saved draft and open dialog in edit mode  _provisional · code_
- **R382** — admin user with saved draft clicks restore button in DATABASE mode → draft.restore — retrieves previously saved draft and populates product dialog with draft values  _provisional · code, git_
- **R386** — exactly one draft exists for user → draft.restore returns the user's saved draft as a Product  _provisional · code, git_
- **R391** — productDataService.findDraft throws exception → logs error with userId and exception, then terminates without crash (prevents draft check failure from aborting caller)  _provisional · code, git_
- **R394** — user has unsaved product data from a previous session → draft.restore — presents a modal dialog offering to restore or discard the draft  _provisional · code, git_
- **R724** — user is editing a draft → draft.save — draft allows users to make changes to a product without affecting the live version until they choose to publish  _provisional · comment_
- **R729** — draft operations in ProductDataService → draft.restore — draft lifecycle supports find operation (retrieve saved drafts)  _provisional · comment_
- **R403** — user is null → draft.save rejects null user — throws NullPointerException (requires non-null user)  _provisional · code, git_
- **R411** — category is deleted via deleteCategory → draft.save — category is removed from all drafts that reference it  _provisional · code, git_
- **R413** — draftProduct is null → draft.save deletes all existing drafts for user and returns null  _provisional · code, git_
- **R418** — draftProduct is non-null with valid or normalised productName → draft.save persists draft with validated product data and returns saved Draft entity  _provisional · code, git_
- **R426** — creating new product with all fields at default values (empty name, price 0 or empty, stock 0, availability COMING, no categories) → draft.save — returns null to skip saving an empty draft with no user input  _provisional · code, git_
- **R744** — draft has been loaded into dialog → draft.save — delete draft from database after restoration (pass null to clear)  _provisional · code_
- **R428** — draft.save called with product having name longer than 200 characters → validation.reject_input — product name is truncated to 200 characters maximum  _provisional · code, git_
- **R431** — user is logged in as admin on MOCK dataset → draft.save — does NOT persist draft (draft auto-save is suppressed for MOCK dataset)  _provisional · code, git_
- **R738** — user edits product properties without publishing → draft.save — Draft entity persists editable product properties separately from the live Product version  _provisional · comment_
- **R746** — draft operations in ProductDataService → draft.save — draft lifecycle supports save operation  _provisional · comment_
- **R978** — user is authenticated and clicks add-category button, then clicks save with empty category name field → validation.reject_input — refuses empty category name and keeps dialog open (validation failure)  _provisional · code, git_
- **R1600** — findCategoriesByIds called with a set containing both existing and non-existing category IDs → category.find_by_ids_filters_missing — filters out missing categories, returning only those that exist in the repository  _provisional · code, git_
- **R1608** — getProductById called with null id → validation.reject_input — rejects null product id (throws NullPointerException)  _provisional · code, git_
- **R1611** — category exists and is referenced by products → product.delete_category — removes category from all products that reference it before deleting the category  _provisional · code, git_
- **R1623** — Category copy constructor receives null argument → validation.reject_input — rejects null category argument with NullPointerException (prevents crash from null dereference)  _provisional · code, git_
- **R440** — caller requests all messages → message.receive — retrieves all messages from the repository  _provisional · code, git_
- **R439** — caller requests the most recent message → message.receive — retrieves the last message ordered by timestamp descending  _provisional · code, git_
- **R751** — application status message exists → message.receive — Message entity represents an application status message with content and date stamp  _provisional · comment_
- **R752** — About view displays application status → message.receive — retrieves the newest message for display in the About view  _provisional · comment_
- **R772** — product.fetch_by_id — retrieving a product by its identifier → product.fetch_by_id returns null when no product exists with the given identifier  _provisional · code_
- **R770** — product.fetch_by_id — identifier parameter is null → validation.reject_input — rejects null identifier with NullPointerException  _provisional · code_
- **R493** — getAllProducts is invoked → product.list — retrieves collection of all products from the catalogue  _provisional · code, git_
- **R508** — findCategoriesByIds called with empty set → product.list — returns empty result set when no category IDs provided  _provisional · code, git_
- **R512** — user switches data set then navigates to new view instance → product.list — new view displays database products (3 products from appDataCache) when data set was switched to DATABASE in previous view  _provisional · code, git_
- **R501** — caller passes null as the ids parameter → validation.reject_input — rejects null input with NullPointerException (requires non-null ids)  _provisional · code, git_
- **R774** — Product entity definition → product.list — product can belong to multiple categories (e.g., Books, Electronics)  _provisional · comment_
- **R777** — cache refresh completes → product.list — consumers always see a consistent pair of product and category snapshots (no stale categories while products reference updated ones)  _provisional · comment_
- **R778** — multiple threads access cached data during refresh → product.list — readers always see a consistent, immutable snapshot even while a refresh is in progress (thread-safe via AtomicReference)  _provisional · comment_
- **R782** — CategoryView is displayed → product.list — displays categories in an Accordion component for navigation  _provisional · comment_
- **R560** — current dataset is DATABASE → product.update — modifies existing product details in database  _provisional · code, git_
- **R564** — current dataset is not DATABASE (mock mode) → product.update — modifies existing product details in mock data list  _provisional · code, git_
- **R569** — user edits a category → product.update — updates category in the system (persists to database or updates mock data depending on current data set)  _provisional · code, git_
- **R576** — user is authenticated as ADMIN role and database dataset is active → product.update — editing a category persists the changes to the database  _provisional · code, git_
- **R577** — user with ADMIN role edits an existing category name → ui.push_update — the updated category name appears in the accordion tab caption  _provisional · code, git_
- **R580** — user has ADMIN role and edits existing product → product.update — editing existing product preserves grid size (update operation, not create)  _provisional · code, git_
- **R549** — category ID is not null and category does not exist → validation.reject_input — rejects update of non-existent category with exception stating category with ID not found  _provisional · code, git_
- **R563** — current data set is DATABASE and persistence fails → validation.reject_input — catches persistence exceptions and displays error notification to user (prevents crash propagation)  _provisional · code, git_
- **R571** — updateCategory called with a different instance of an existing category (same ID, different name) → product.update — returns the existing instance with its name updated from the passed-in instance, not the passed-in instance itself  _provisional · code, git_
- **R574** — updateCategory called with null argument → validation.reject_input — rejects null category parameter (throws NullPointerException)  _provisional · code, git_
- **R1876** — Thread.sleep is interrupted during artificial delay → suppresses InterruptedException without propagating (continues execution)  _provisional · code, git_
- **R259** — user interacts with About page → session.invalidate — tab or detail selections never persist (stated non-persistence contract)  _provisional · code_
- **R175** — verifyPassword called with null rawPassword argument → validation.reject_input — rejects null raw password with NullPointerException  _provisional · code, comment, git_
- **R170** — raw password parameter is null → validation.reject_input — rejects null password with NullPointerException (requires non-null raw password)  _provisional · code, git_
- **R991** — text area is not visible (editor not opened) and blur event occurs → draft.save — does not save message when blur occurs with editor already closed  _provisional · code, git_
- **R1455** — message save completes successfully → ui.push_update — label displays the newly saved message text  _provisional · code_
- **R996** — button clicked with empty name input field → ui.display_default_name — displays 'Stranger' as default name when input is empty  _provisional · code, git_
- **R1458** — AboutView is displayed to user → ui.default_tab_selection — first tab is selected by default when TabSheet is rendered  _provisional · code_
- **R1023** — broadcast event received but UI instance is null (detached or not yet attached) → returns early without attempting UI update — prevents null-pointer crash  _provisional · code, git_
- **R1025** — user clicks on Accordion tab at index 1 (Electronics category) → ui.push_update — ComboBox value updates to 'Electronics' when Accordion tab is clicked (synchronization between components)  _provisional · code, git_
- **R1026** — user with ADMIN role clicks edit category button → ui.push_update — opens dialog window with caption 'Edit Category' for editing category  _provisional · code, git_
- **R1465** — user selects 'Garden' category from ComboBox → ui.push_update — selecting 'Garden' in ComboBox updates Accordion to display 'Garden' tab as selected  _provisional · code_
- **R1024** — user with admin role is authenticated and view is in edit mode → ui.push_update — edit button remains hidden when another admin user logs in during an active edit session (UI state preservation during concurrent login changes)  _provisional · code, git_
- **R1027** — category is edited and saved → ui.push_update — edited category remains selected in both ComboBox and Accordion after update  _provisional · code, git_
- **R1028** — user toggles data source in CategoryView → ui.push_update — CategoryView switches between mock data (3 categories) and database data (2 categories) when button is clicked  _provisional · code, git_
- **R1029** — data set is toggled from MOCK to DATABASE and back to MOCK → ui.push_update — the view remembers and returns the MOCK data set state after toggling back (the test verifies the view's state-tracking contract)  _provisional · code, git_
- **R1466** — HelloView is rendered → ui.push_update — the view presents a DateField with date format 'yyyy-MM-dd' (testable contract)  _provisional · code_
- **R1459** — About view is displayed → ui.push_update — the newest Message is always displayed in the About view  _provisional · comment_
- **R1460** — Vaadin @Push enabled and UI event arrives on WebSocket thread → ui.push_update — bridges Spring Security thread-local context with Vaadin session-scoped storage so push threads carry authentication  _provisional · comment_
- **R1461** — authentication changes while using @Push (WebSocket threads) → ui.push_update — bridges Spring Security thread-local context with Vaadin session-scoped storage so authentication is available on push threads that lack HTTP session context  _provisional · comment_
- **R1462** — view detaches → ui.push_update — views must unregister on detach to avoid memory leaks (documented contract)  _provisional · comment_
- **R1864** — UI test toggles data set from MOCK to DATABASE and back to MOCK → ui.test_datasource_toggle — switching data set twice (MOCK → DATABASE → MOCK) restores MOCK state  _provisional · code, git_
- **R647** — user has USER role and mock dataset is active → user.authorize_role — Add Category button is visible to authenticated USER-role users on mock dataset  _provisional · code, git_
- **R648** — user is authenticated with ADMIN role → user.authorize_role — edit category button is visible when user has ADMIN role  _provisional · code, git_
- **R649** — user is authenticated with ADMIN role and accordion tab is changed → user.authorize_role — edit category button remains visible after switching accordion tabs  _provisional · code, git_
- **R823** — admin user edits user in UserManagementView → user.authorize_role — allows administrators to edit user roles  _provisional · comment_
- **R822** — view is accessed → user.authorize_role — admin-only view enforces administrator role requirement for user management operations  _provisional · comment_
- **R653** — ComboBox for non-current user → user.authorize_role — ComboBox is enabled for non-current users (implying role change is permitted)  _provisional · code, git_
- **R656** — user initiates registration → user.create — register new user account with username and default password  _provisional · code, git_
- **R657** — username is null on save button click → user.create — handles null username contract by returning early without error  _provisional · code, git_
- **R838** — userId exists in repository → user.fetch_by_id — retrieves User entity by primary key  _provisional · code_
- **R839** — userId does not exist in repository → user.fetch_by_id — returns null when user not found  _provisional · code_
- **R837** — userId parameter is null → user.fetch_by_id — rejects null userId (requires non-null parameter)  _provisional · code_
- **R854** — UserManagementView grid is populated → user.list — grid displays all users in the system (test expects 3 users visible)  _provisional · code_
- **R846** — admin user views UserManagementView → user.list — displays all users in a Grid component  _provisional · comment_
- **R848** — administrator accesses UserManagementView → user.list — displays Grid of all users for administrator review  _provisional · comment_
- **R691** — username returned by findAll() is looked up via findByUsername() with exact same string → user.list ⊒ jpa.query_repository — findByUsername() resolves a username returned by findAll() (exact case match)  _provisional · code, git_
- **R692** — user service returns empty list → user.list — grid component is present and displays zero users when no users exist  _provisional · code, git_
- **R845** — admin accesses UserManagementView → user.list — displays Grid of all users for administrators  _provisional · comment_
- **R849** — administrator accesses UserManagementView → user.list — displays grid of all users for administrators  _provisional · comment_
- **R850** — user has admin role → user.list — displays grid of all users to administrators  _provisional · comment_
- **R851** — user accesses user management view → user.list — displays grid of all users for administrators  _provisional · comment_
- **R852** — administrator accesses UserManagementView → user.list — displays grid of all users to administrators  _provisional · comment_
- **R853** — admin user accesses UserManagementView → user.list — displays grid of all users for administrator viewing  _provisional · comment_
- **R1228** — CategoryView accordion on initial load → ui.navigate_view — a category is selected by default (not null)  _provisional · code, git_
- **R1516** — ProductView pie chart is rendered → vaadin.render_chart — pie chart displays with title 'Stock by Category'  _provisional · code_
- **R1331** — AboutView is rendered with a message → vaadin.render_grid — TextArea component with id 'admins-text-area' is hidden by default (not visible)  _provisional · code, git_
- **R1274** — ProductView has a pie chart component and availability filter is set to AVAILABLE → product.list — filtering products by availability updates the pie chart to show one category for the single matching product  _provisional · code, git_
- **R1732** — category delete in ProductDataService → jpa.delete_entity — category delete performs cascading delete (removes dependent entities)  _provisional · comment_
- **R1733** — draft cleanup in ProductDataService → jpa.delete_entity — draft lifecycle includes duplicate cleanup (removes duplicate draft entries)  _provisional · comment_
- **R833** — user is admin → user.delete — allows administrators to delete users  _provisional · comment_
- **R658** — actor is admin and target user is not self → user.delete — removes user account from system  _provisional · code, git_
- **R855** — user is admin → user.update — allows administrators to edit user roles  _provisional · comment_
- **R858** — UserIdentity instance created → user identity is immutable once constructed  _provisional · comment_
- **R859** — administrator interacts with user in Grid → user.update — allows administrators to edit user roles  _provisional · comment_
- **R860** — admin edits user in UserManagementView → user.update — allows administrators to edit user roles  _provisional · comment_
- **R1678** — repository query returns null → rejects null result with IllegalStateException — repository returning null should not happen but is guarded  _provisional · code, git_
- **R1673** — exception occurs during product refresh → catches all exceptions and logs error (app_data_product_cache_refresh_failed) — prevents refresh failure from propagating  _provisional · code, git_
- **R1694** — findCategoriesByIds called with null argument → validation.reject_input — rejects null set argument with NullPointerException  _provisional · code, git_
- **R1757** — username parameter is null → validation.reject_input — rejects null username with NullPointerException (requires non-null contract)  _provisional · git_
- **R763** — Product copy constructor receives null argument → validation.reject_input — requires non-null source Product (rejects null with NullPointerException)  _provisional · code_
- **R759** — product categorisation → product.create — category labels products into logical groups (Books, Electronics, etc.)  _provisional · comment_
- **R760** — category identity → product.create — each category has a unique name  _provisional · comment_
- **R761** — product-category association → product.create — category can be associated with multiple products  _provisional · comment_
- **R764** — AddProductDialog is opened without an existing product → product.create — dialog supports adding a new product (with name, price, availability, stock count, and categories)  _provisional · comment_
- **R765** — ProductDataService test scope → product.create — ProductDataService supports product CRUD operations (stated in test suite scope)  _provisional · comment_
- **R481** — deleteProduct called with null id → product.delete — rejects null product id (throws NullPointerException)  _provisional · code, git_
- **R482** — category to be deleted has no products or drafts referencing it → product.delete — category is deleted without modifying any products  _provisional · code, git_
- **R483** — category to be deleted has no products or drafts referencing it → product.delete — unrelated products are not saved (no unnecessary database writes)  _provisional · code, git_
- **R484** — deleteCategory called with ID not found in repository → product.delete (category variant) — deletion is silent when category does not exist, does not throw exception  _provisional · code, git_
- **R766** — ProductDataService test scope → product.delete — ProductDataService supports product CRUD operations (stated in test suite scope)  _provisional · comment_
- **R142** — close() is called multiple times on the same UserScope instance → prevents duplicate MDC restoration — subsequent close() calls after the first are no-ops  _provisional · code, git_
- **R1861** — exception occurs during SecurityContextHolder.clearContext() → guarantees parent tearDown executes even if security context clearing fails  _provisional · code, git_
- **R995** — button clicked multiple times with name input populated → ui.add_multiple_labels — multiple button clicks add multiple labels containing the input name  _provisional · code, git_
- **R1031** — messageService returns null (no admin message set) → ui.display_default_text — displays default text 'No admin note has been set.' when no message exists  _provisional · code, git_
- **R1036** — CategoryView is recreated and the previous view had switched to DATABASE data set → ui.restore_view_state — new view instance restores the remembered data set selection from a previous view  _provisional · code, git_
- **R1037** — checkbox with caption 'Show details' is checked → ui.show_details — all detail labels (containing 'Dummy details for tab') become visible  _provisional · code, git_
- **R1121** — user with ADMIN role blurs text area after entering whitespace-padded text → validation.reject_input — whitespace is trimmed from text area input before saving  _provisional · code, git_
- **R1444** — admin edits the note → message.send — admin can edit the note via inline text area; changes are persisted via MessageService  _provisional · comment_
- **R1446** — admin note is updated → ui.push_update — broadcasts changes to all connected UIs so all users see the latest admin note  _provisional · comment_
- **R1896** — application is browsed without login → user.authenticate — anonymous user is treated as Guest (no login page or access control rules for Vaadin UI)  _provisional · comment_
- **R1447** — user toggles data source → supports toggling between mock data and database data  _provisional · comment_
- **R1865** — UserIdMdcFilter test execution (regardless of success or failure) → filter.cleanup_test_state — MDC userId is always cleared after test, preventing state leakage between tests  _provisional · comment_
- **R240** — UserIdMdcFilter processes request that throws exception → session.store_attribute — MDC userId is always cleared after request processing, regardless of success or failure  _provisional · comment_
- **R1** — UserIdMdcFilter processes a request → session.store_attribute — MDC userId is correctly set during request processing  _OPEN — needs decision · comment_
- **R754** — application status message is displayed → message.send — delivers newest application status message to About view with content and date stamp  _provisional · comment_
- **R755** — admin note is updated via MessageService → ui.push_update — broadcasts admin note changes to all connected UIs in real-time  _provisional · comment_
- **R1452** — user input is displayed in the note → validation.reject_input — user input is sanitized with JSoup before display to prevent XSS  _provisional · comment_
- **R1457** — views remain attached beyond their lifecycle → requires explicit register-on-attach and unregister-on-detach to prevent memory leaks  _provisional · comment_
- **R1472** — user views the About page → message.receive — all users see the latest admin note (message of the day)  _provisional · comment_
- **R1517** — content is displayed via Vaadin components with default ContentMode.TEXT → sanitization NOT required — framework escapes HTML automatically in text mode  _provisional · comment_
- **R1518** — specific tags need to be allowed (e.g. <b>, <i>) → validation.reject_input — allows caller to specify custom Safelist to permit specific HTML tags  _provisional · comment_

_Cross-cutting concerns (used throughout): `code_quality`, `framework`, `persistence`, `project_management`, `testing`, `utilities`._

## (uncategorised)

### Behaviour

- **R1896** — application is browsed without login → user.authenticate — anonymous user is treated as Guest (no login page or access control rules for Vaadin UI)  _provisional · comment_

### Implementation

- **R1894** — user clicks Cancel button → ui.dialog.log_cancel — logs add_category_dialog_cancel at DEBUG level  _provisional · code, git_
- **R1895** — user clicks Save button and validation passes → ui.dialog.log_save — logs category_dialog_save with mode (edit/add) and category name at INFO level  _provisional · code, git_

## domain

### Behaviour

#### category

- **R716** — category operations in ProductDataService → validation.reject_input — category CRUD includes duplicate-name detection (rejects duplicate category names)  _provisional · comment_
- **R350** — name parameter is null → returns null when given null name (accepts null input)  _provisional · code, git_
- **R351** — no category matches the given name → returns null when no category with matching name is found  _provisional · code, git_
- **R352** — a category with matching name exists → returns the Category whose name equals the given name  _provisional · code, git_
- **R367** — view configuration supports data source toggle → supports toggling between mock data and database data for category operations  _provisional · code, comment_
- **R368** — editingCategory is not null (update mode) → category.update — preserves entity identity (ID and version) for optimistic locking during update  _provisional · code, git_
- **R369** — user edits a category name in a non-first accordion tab → ui.maintain_selection — after saving an edited category, the edited category remains selected in both the accordion and the combobox (does not jump to the first tab)  _provisional · code, git_
- **R718** — updateCategory is called → category CRUD includes duplicate-name detection (stated contract)  _provisional · comment_

#### draft

- **R373** — category exists and is referenced by drafts → draft.delete_category — removes category from all drafts that reference it before deleting the category  _provisional · code, git_

##### restore

- **R385** — no drafts exist for user → draft.restore returns null when user has no saved draft  _provisional · code, git_
- **R401** — admin user logs in to DATABASE dataset AND no draft exists for that user → draft.restore — does not restore draft (no dialog shown when no draft exists)  _provisional · code, git_
- **R726** — draft.restore is invoked for a product draft with non-null ID → draft.restore — retrieve previously saved draft and open dialog in edit mode  _provisional · code_
- **R378** — user parameter is null → draft.restore rejects null user — requires non-null user parameter (documented contract via Objects.requireNonNull)  _provisional · code, git_
- **R380** — multiple drafts exist for user → draft.restore returns first draft and deletes duplicate drafts (data integrity correction)  _provisional · code, git_
- **R382** — admin user with saved draft clicks restore button in DATABASE mode → draft.restore — retrieves previously saved draft and populates product dialog with draft values  _provisional · code, git_
- **R386** — exactly one draft exists for user → draft.restore returns the user's saved draft as a Product  _provisional · code, git_
- **R391** — productDataService.findDraft throws exception → logs error with userId and exception, then terminates without crash (prevents draft check failure from aborting caller)  _provisional · code, git_
- **R394** — user has unsaved product data from a previous session → draft.restore — presents a modal dialog offering to restore or discard the draft  _provisional · code, git_
- **R724** — user is editing a draft → draft.save — draft allows users to make changes to a product without affecting the live version until they choose to publish  _provisional · comment_
- **R729** — draft operations in ProductDataService → draft.restore — draft lifecycle supports find operation (retrieve saved drafts)  _provisional · comment_

##### save

- **R298** — Draft constructor is called with null user parameter → validation.reject_input — rejects null user with NullPointerException  _provisional · code, git_
- **R403** — user is null → draft.save rejects null user — throws NullPointerException (requires non-null user)  _provisional · code, git_
- **R411** — category is deleted via deleteCategory → draft.save — category is removed from all drafts that reference it  _provisional · code, git_
- **R413** — draftProduct is null → draft.save deletes all existing drafts for user and returns null  _provisional · code, git_
- **R418** — draftProduct is non-null with valid or normalised productName → draft.save persists draft with validated product data and returns saved Draft entity  _provisional · code, git_
- **R426** — creating new product with all fields at default values (empty name, price 0 or empty, stock 0, availability COMING, no categories) → draft.save — returns null to skip saving an empty draft with no user input  _provisional · code, git_
- **R744** — draft has been loaded into dialog → draft.save — delete draft from database after restoration (pass null to clear)  _provisional · code_
- **R428** — draft.save called with product having name longer than 200 characters → validation.reject_input — product name is truncated to 200 characters maximum  _provisional · code, git_
- **R431** — user is logged in as admin on MOCK dataset → draft.save — does NOT persist draft (draft auto-save is suppressed for MOCK dataset)  _provisional · code, git_
- **R738** — user edits product properties without publishing → draft.save — Draft entity persists editable product properties separately from the live Product version  _provisional · comment_
- **R746** — draft operations in ProductDataService → draft.save — draft lifecycle supports save operation  _provisional · comment_

#### message

- **R307** — user views About page → message.receive — displays latest admin-editable message (message of the day) to all users  _corroborated · code, comment, git_
- **R440** — caller requests all messages → message.receive — retrieves all messages from the repository  _provisional · code, git_
- **R439** — caller requests the most recent message → message.receive — retrieves the last message ordered by timestamp descending  _provisional · code, git_
- **R751** — application status message exists → message.receive — Message entity represents an application status message with content and date stamp  _provisional · comment_
- **R752** — About view displays application status → message.receive — retrieves the newest message for display in the About view  _provisional · comment_

##### send

- **R308** — admin saves message in AboutView editor → message.send — persists admin note, broadcasts to all connected UIs, and displays it to all users  _provisional · code, comment, git_
- **R450** — adminsNoteField is not visible → message.send — does not save or broadcast (early return when editor not visible)  _provisional · code, git_
- **R448** — updateMessage is called with null → validation.reject_input — rejects null message input (throws NullPointerException with message 'Message cannot be null')  _provisional · code, git_
- **R451** — message save completes successfully → ui.push_update — label displays the newly saved message text  _provisional · code, git_
- **R754** — application status message is displayed → message.send — delivers newest application status message to About view with content and date stamp  _provisional · comment_
- **R755** — admin note is updated via MessageService → ui.push_update — broadcasts admin note changes to all connected UIs in real-time  _provisional · comment_

#### product

- **R314** — product with given ID exists in repository → product.delete — remove product from catalogue (deletes the product by ID)  _provisional · code, comment, git_
- **R476** — deleteCategory called with a category ID → product.delete — removes category from catalogue (deletes category entity from database)  _provisional · code, git_
- **R477** — category is deleted via deleteCategory → product.delete — category is removed from all products that reference it  _provisional · code, git_
- **R472** — deleteProduct called with ID of non-existent product → validation.reject_input — rejects non-existent product ID with IllegalArgumentException stating product not found  _provisional · code, git_
- **R473** — product.delete called with non-existent product ID → product.delete — rejects deletion of non-existent product with IllegalArgumentException  _provisional · code, git_
- **R481** — deleteProduct called with null id → product.delete — rejects null product id (throws NullPointerException)  _provisional · code, git_
- **R482** — category to be deleted has no products or drafts referencing it → product.delete — category is deleted without modifying any products  _provisional · code, git_
- **R483** — category to be deleted has no products or drafts referencing it → product.delete — unrelated products are not saved (no unnecessary database writes)  _provisional · code, git_
- **R484** — deleteCategory called with ID not found in repository → product.delete (category variant) — deletion is silent when category does not exist, does not throw exception  _provisional · code, git_
- **R766** — ProductDataService test scope → product.delete — ProductDataService supports product CRUD operations (stated in test suite scope)  _provisional · comment_
- **R772** — product.fetch_by_id — retrieving a product by its identifier → product.fetch_by_id returns null when no product exists with the given identifier  _provisional · code_
- **R770** — product.fetch_by_id — identifier parameter is null → validation.reject_input — rejects null identifier with NullPointerException  _provisional · code_
- **R316** — user clears all product filters in ProductView → product.list — pie chart updates to reflect all product categories (2 categories: Books and Electronics)  _corroborated · code, comment, git_
- **R317** — ProductView has a pie chart component and availability filter is set to AVAILABLE → product.list — filtering products by availability updates the pie chart to show one category for the single matching product  _provisional · code, comment, git_
- **R319** — minimum stock filter set to zero → product.list — shows all products when minimum stock filter is zero  _provisional · code, comment, git_
- **R353** — caller requests all categories and products → product.list — returns a map keyed by entity class (Product.class, Category.class) with corresponding entity lists as values  _provisional · code, git_
- **R493** — getAllProducts is invoked → product.list — retrieves collection of all products from the catalogue  _provisional · code, git_
- **R508** — findCategoriesByIds called with empty set → product.list — returns empty result set when no category IDs provided  _provisional · code, git_
- **R512** — user switches data set then navigates to new view instance → product.list — new view displays database products (3 products from appDataCache) when data set was switched to DATABASE in previous view  _provisional · code, git_
- **R501** — caller passes null as the ids parameter → validation.reject_input — rejects null input with NullPointerException (requires non-null ids)  _provisional · code, git_
- **R774** — Product entity definition → product.list — product can belong to multiple categories (e.g., Books, Electronics)  _provisional · comment_
- **R777** — cache refresh completes → product.list — consumers always see a consistent pair of product and category snapshots (no stale categories while products reference updated ones)  _provisional · comment_
- **R778** — multiple threads access cached data during refresh → product.list — readers always see a consistent, immutable snapshot even while a refresh is in progress (thread-safe via AtomicReference)  _provisional · comment_
- **R782** — CategoryView is displayed → product.list — displays categories in an Accordion component for navigation  _provisional · comment_
- **R325** — name filter set to 'Gadget' AND availability filter set to AVAILABLE → product.search — returns empty result set when filters specify conflicting criteria (no products match)  _corroborated · code, comment, git_
- **R328** — availability filter selects only products with AVAILABLE status (one product: Book A) → product.search — pie chart displays exactly one category (Books) corresponding to the single matching product  _corroborated · code, comment, git_
- **R340** — name filter set to 'Book' on MOCK data set → product.search — filters products by name, matching 2 products (Book A and Book C)  _corroborated · code, comment, git_
- **R528** — product name filter applied with case-mismatched input → product.search — name filtering is case-insensitive (finds 'Gadget B' when filter value is 'gadget')  _corroborated · code, comment_
- **R529** — product name filter receives text with no matching products → product.search — returns empty result set when filter value matches no products  _corroborated · code, comment_
- **R324** — user applies multiple filters then clicks clear filters button → product.search — clearing filters resets all active filters and displays all products in the grid  _provisional · code, comment, git_
- **R326** — product name filter set to 'Book' AND minimum price filter set to '1' → product.search — returns only products matching both name substring 'Book' AND price >= 1 (Book A at 12.99 matches; Book C at 7.50 excluded by price)  _provisional · code, comment, git_
- **R330** — name filter receives whitespace-only input → product.search — whitespace-only name filter shows all products (no filtering applied)  _provisional · code, comment, git_
- **R332** — price filter set to value exactly matching a product price → product.search — price maximum filter is inclusive (products with price exactly equal to the maximum pass the filter)  _provisional · code, comment, git_
- **R335** — filtering products by minimum price where product price equals the filter threshold exactly → product.search — products with price exactly equal to the minimum price threshold are included in search results (boundary is inclusive)  _provisional · code, comment, git_
- **R338** — stock minimum filter receives invalid (non-numeric) input → validation.reject_input — invalid stock input is rejected and shows all products (no filtering applied)  _provisional · code, comment, git_
- **R527** — product name filter is set to non-empty value then cleared (set to empty string) → product.search — clearing the name filter displays all products (all three products in the mock dataset are shown)  _provisional · code, comment_
- **R530** — stock minimum filter value exactly matches product stock → product.search — products with stock exactly equal to the minimum threshold pass the filter (boundary is inclusive)  _provisional · code, git_
- **R533** — name filter 'Book' active after switch to DATABASE data set → product.search — filters products by name, matching 2 products (Book A and Book C in database)  _provisional · code, git_
- **R790** — category name matches an existing category → product.search — retrieves category by exact name match, returning the matching category  _provisional · code_
- **R791** — category name does not match any existing category → product.search — returns null when no category matches the given name  _provisional · code_
- **R531** — product grid filter is active when data set is switched to DATABASE then back to MOCK → product.search — filter remains active after toggling data set back to original (filter state persists across data set switches)  _provisional · code, git_
- **R532** — user switches data set while filters are active → product.search — active filters are re-applied to the new data set after switch (filter state persists across data set changes)  _provisional · code, git_
- **R789** — category name parameter is null → product.search — rejects null category name (requires non-null parameter)  _provisional · code_
- **R792** — ProductView displays products with availability states → product.search — filter products by availability (AVAILABLE, COMING, DISCONTINUED)  _provisional · comment_
- **R794** — ProductView filtering logic operates on product data → product.search — filter products by category (Books, Electronics) in ProductView  _provisional · comment_
- **R797** — ProductView filtering logic operates on product data → product.search — filters products by price maximum constraint  _provisional · comment_
- **R798** — ProductView displays product catalogue with filtering → product.search — ProductView provides filtering logic over product catalogue (price, availability, stock, category)  _provisional · comment_
- **R341** — constructor receives existingProduct parameter → product.update — dialog supports editing an existing product (title changes to 'Edit Product', fields pre-filled from existingProduct)  _corroborated · code, comment, git_
- **R301** — updateCategory called → validation.reject_input — requires category name to be non-null  _provisional · code, git_
- **R560** — current dataset is DATABASE → product.update — modifies existing product details in database  _provisional · code, git_
- **R564** — current dataset is not DATABASE (mock mode) → product.update — modifies existing product details in mock data list  _provisional · code, git_
- **R569** — user edits a category → product.update — updates category in the system (persists to database or updates mock data depending on current data set)  _provisional · code, git_
- **R576** — user is authenticated as ADMIN role and database dataset is active → product.update — editing a category persists the changes to the database  _provisional · code, git_
- **R577** — user with ADMIN role edits an existing category name → ui.push_update — the updated category name appears in the accordion tab caption  _provisional · code, git_
- **R580** — user has ADMIN role and edits existing product → product.update — editing existing product preserves grid size (update operation, not create)  _provisional · code, git_
- **R581** — user has ADMIN role and edits existing product name → product.update — updated product name appears in grid after save  _provisional · code, git_
- **R536** — updateCategory called with a different instance of an existing category (same ID and name) → product.update — allows updating a category with the same name when it is a different instance of the same existing category (same ID)  _provisional · code, git_
- **R549** — category ID is not null and category does not exist → validation.reject_input — rejects update of non-existent category with exception stating category with ID not found  _provisional · code, git_
- **R563** — current data set is DATABASE and persistence fails → validation.reject_input — catches persistence exceptions and displays error notification to user (prevents crash propagation)  _provisional · code, git_
- **R571** — updateCategory called with a different instance of an existing category (same ID, different name) → product.update — returns the existing instance with its name updated from the passed-in instance, not the passed-in instance itself  _provisional · code, git_
- **R574** — updateCategory called with null argument → validation.reject_input — rejects null category parameter (throws NullPointerException)  _provisional · code, git_
- **R805** — ProductDataService test scope → product.update — ProductDataService supports product CRUD operations (stated in test suite scope)  _provisional · comment_

##### create

- **R311** — constructor receives existingProduct as null → product.create — dialog supports adding a new product (title is 'Add Product', fields use default values)  _corroborated · code, comment, git_
- **R460** — user clicks Save button in product add dialog after filling valid data → draft.save — does NOT save draft when save operation completes normally (draft save is suppressed on successful product save)  _provisional · code, git_
- **R466** — authenticated user adds a category via UI with DATABASE dataset → product.create — new category is persisted to database (caller observes category stored)  _provisional · code, git_
- **R467** — saving new category on mock dataset → product.create — new category is added to accordion UI without persisting to database (mock dataset behaviour)  _provisional · code, git_
- **R471** — user with USER role is logged in and DATABASE dataset is active → product.create — adding a product with selected categories persists the product to the database with categories resolved  _provisional · code, git_
- **R763** — Product copy constructor receives null argument → validation.reject_input — requires non-null source Product (rejects null with NullPointerException)  _provisional · code_
- **R759** — product categorisation → product.create — category labels products into logical groups (Books, Electronics, etc.)  _provisional · comment_
- **R760** — category identity → product.create — each category has a unique name  _provisional · comment_
- **R761** — product-category association → product.create — category can be associated with multiple products  _provisional · comment_
- **R764** — AddProductDialog is opened without an existing product → product.create — dialog supports adding a new product (with name, price, availability, stock count, and categories)  _provisional · comment_
- **R765** — ProductDataService test scope → product.create — ProductDataService supports product CRUD operations (stated in test suite scope)  _provisional · comment_

#### user

- **R343** — VaadinSession.getCurrent() returns null (no Vaadin session available) → setAuthentication handles absence of VaadinSession gracefully — does not throw NullPointerException  _provisional · code, comment, git_
- **R608** — authenticating a user with correct password → user.authenticate — verifies user credentials (password matches encoded hash)  _provisional · code, comment_
- **R584** — verifyPassword called with null user parameter → user.authenticate — rejects null user (throws NullPointerException)  _provisional · code, git_
- **R590** — raw password matches stored hash → user.authenticate — returns true when password matches  _provisional · code, git_
- **R606** — setAuthentication called with an Authentication object → user.authenticate — stores authentication in SecurityContextHolder (fallback path ensures authentication is preserved)  _provisional · code, git_
- **R812** — no real authentication implemented → user.authenticate — demo treats user as unauthenticated Guest by default (no real authentication)  _provisional · comment_
- **R583** — checking if user has authenticated session → user.authenticate — determines whether user is logged in (authenticated session established)  _provisional · code, git_
- **R587** — raw password parameter is null → validation.reject_input — rejects null raw password with NullPointerException  _provisional · code, git_
- **R588** — user's stored password hash is null or empty → user.authenticate — returns false and logs warning when no stored hash exists  _provisional · code, git_
- **R589** — raw password does not match stored hash → user.authenticate — returns false and logs warning when password verification fails  _provisional · code, git_
- **R598** — login button is clicked AND selected username does not exist in database → user.authenticate — rejects authentication attempt for non-existent user (deterministic behavior: does not invent users)  _provisional · code, git_
- **R599** — login button is clicked AND user exists AND password verification fails → user.authenticate — rejects authentication when password does not match (password is username.toLowerCase())  _provisional · code, git_
- **R600** — user attempts login via popup → user.authenticate — verify user credentials (username lookup + password verification) and establish session  _provisional · code, git_
- **R602** — user text is requested for display → user.authenticate — formats user display text as 'User: {username} ({role})' with guest fallbacks for missing credentials  _provisional · code, git_
- **R607** — user has empty stored password hash → user.authenticate — rejects authentication when stored hash is empty (returns false)  _provisional · code, git_
- **R609** — verifyPassword called with a user whose stored hash is null → user.authenticate — rejects authentication when stored password hash is null (returns false)  _provisional · code, git_
- **R807** — user account in system → user.authenticate — user can log in to the system (users have authentication capability)  _provisional · comment_
- **R656** — user initiates registration → user.create — register new user account with username and default password  _provisional · code, git_
- **R657** — username is null on save button click → user.create — handles null username contract by returning early without error  _provisional · code, git_
- **R345** — actor lacks admin role → user.authorize_role — restricts user deletion to admin role (non-admin sees access denied notification)  _provisional · code, comment, git_
- **R671** — actor is the user being deleted → user.delete — prevents self-deletion (button disabled, user cannot delete their own account)  _provisional · code, git_
- **R667** — administrator deleting user in UserManagementView → user.delete — allows administrators to delete users  _provisional · comment_
- **R833** — user is admin → user.delete — allows administrators to delete users  _provisional · comment_
- **R658** — actor is admin and target user is not self → user.delete — removes user account from system  _provisional · code, git_
- **R668** — user.delete operation invoked with valid userId → user.delete — removes user account from the system  _provisional · code, git_
- **R669** — userId parameter is null → validation.reject_input — rejects null userId with NullPointerException  _provisional · code, git_
- **R670** — userId does not correspond to existing user → validation.reject_input — rejects deletion of non-existent user with IllegalArgumentException  _provisional · code, git_
- **R674** — user attempts to delete their own account via the delete button → navigation.restrict_view — the current user's delete button is disabled, preventing self-deletion  _provisional · code, git_
- **R675** — user interacts with their own user row in the grid → user.delete — the current user is never deleted via userService.removeUser  _provisional · code, git_
- **R838** — userId exists in repository → user.fetch_by_id — retrieves User entity by primary key  _provisional · code_
- **R839** — userId does not exist in repository → user.fetch_by_id — returns null when user not found  _provisional · code_
- **R837** — userId parameter is null → user.fetch_by_id — rejects null userId (requires non-null parameter)  _provisional · code_
- **R304** — user is admin → user.list — displays grid of all users to administrators  _corroborated · code, comment, git_
- **R346** — UserManagementView is accessed → user.list — retrieve and display collection of users in the management view  _provisional · code, comment, git_
- **R854** — UserManagementView grid is populated → user.list — grid displays all users in the system (test expects 3 users visible)  _provisional · code_
- **R846** — admin user views UserManagementView → user.list — displays all users in a Grid component  _provisional · comment_
- **R848** — administrator accesses UserManagementView → user.list — displays Grid of all users for administrator review  _provisional · comment_
- **R680** — loading all usernames for display or processing → user.list — retrieves collection of valid, non-empty, trimmed usernames from all users  _provisional · code, git_
- **R691** — username returned by findAll() is looked up via findByUsername() with exact same string → user.list ⊒ jpa.query_repository — findByUsername() resolves a username returned by findAll() (exact case match)  _provisional · code, git_
- **R692** — user service returns empty list → user.list — grid component is present and displays zero users when no users exist  _provisional · code, git_
- **R845** — admin accesses UserManagementView → user.list — displays Grid of all users for administrators  _provisional · comment_
- **R849** — administrator accesses UserManagementView → user.list — displays grid of all users for administrators  _provisional · comment_
- **R850** — user has admin role → user.list — displays grid of all users to administrators  _provisional · comment_
- **R851** — user accesses user management view → user.list — displays grid of all users for administrators  _provisional · comment_
- **R852** — administrator accesses UserManagementView → user.list — displays grid of all users to administrators  _provisional · comment_
- **R853** — admin user accesses UserManagementView → user.list — displays grid of all users for administrator viewing  _provisional · comment_
- **R305** — user attempts to change their own role → navigation.restrict_view — prevents user from changing their own role (self-demotion guard)  _provisional · code, git_
- **R703** — administrator changes another user's role successfully → user.update — updates user role and persists change to database  _provisional · code, git_
- **R712** — user role change interaction on non-current user → user.update — changing a user's role via the UI ComboBox persists the role change through the service layer  _provisional · code, git_
- **R707** — administrator editing user in UserManagementView → user.update — allows administrators to edit user roles  _provisional · comment_
- **R855** — user is admin → user.update — allows administrators to edit user roles  _provisional · comment_
- **R708** — username already exists and belongs to a different user → validation.reject_input — rejects update when username conflicts with another user  _provisional · code, git_
- **R710** — role update fails with exception → validation.reject_input — catches exception during role update, shows error notification, and refreshes grid to restore previous state  _provisional · code, git_
- **R714** — user interacts with their own user row in the grid → user.update — the current user's role is never updated via userService.updateUser  _provisional · code, git_
- **R858** — UserIdentity instance created → user identity is immutable once constructed  _provisional · comment_
- **R859** — administrator interacts with user in Grid → user.update — allows administrators to edit user roles  _provisional · comment_
- **R860** — admin edits user in UserManagementView → user.update — allows administrators to edit user roles  _provisional · comment_
- **R862** — user has admin role → user.update — allows administrators to edit user roles  _provisional · comment_
- **R863** — admin user interacts with user in grid → user.update — allows administrators to edit user roles  _provisional · comment_

##### authorize_role

- **R344** — user role becomes non-ADMIN during active session → navigation.restrict_view — rebuilds view to show access-denied when role is revoked mid-session (defense-in-depth)  _corroborated · code, comment, git_
- **R638** — authority string starts with ROLE_ but cannot be parsed as User.Role enum value → user.authorize_role — ignores unknown role in authorities and continues to fallback (does not crash on IllegalArgumentException)  _provisional · code, git_
- **R647** — user has USER role and mock dataset is active → user.authorize_role — Add Category button is visible to authenticated USER-role users on mock dataset  _provisional · code, git_
- **R648** — user is authenticated with ADMIN role → user.authorize_role — edit category button is visible when user has ADMIN role  _provisional · code, git_
- **R649** — user is authenticated with ADMIN role and accordion tab is changed → user.authorize_role — edit category button remains visible after switching accordion tabs  _provisional · code, git_
- **R823** — admin user edits user in UserManagementView → user.authorize_role — allows administrators to edit user roles  _provisional · comment_
- **R815** — user is admin → user.authorize_role — admins can edit the note via inline text area  _provisional · comment_
- **R816** — user has role assignment → user.authorize_role — user has different roles (GUEST, USER, ADMIN) that govern access  _provisional · comment_
- **R818** — user role-based access → user.authorize_role — User entity supports role-based authorization (GUEST, USER, ADMIN roles)  _provisional · comment_
- **R819** — user browses application → user.authorize_role — browsing is allowed by default; anonymous user treated as Guest (no access control rules for Vaadin UI)  _provisional · comment_
- **R822** — view is accessed → user.authorize_role — admin-only view enforces administrator role requirement for user management operations  _provisional · comment_
- **R653** — ComboBox for non-current user → user.authorize_role — ComboBox is enabled for non-current users (implying role change is permitted)  _provisional · code, git_

### Implementation

#### category

- **R348** — test data requires category entities → creates two category entities: Books and Electronics  _provisional · code, git_
- **R349** — product.getCategories() returns null → skips null category collections when iterating products  _provisional · code, git_
- **R354** — currentDataSet equals DATABASE → retrieves categories from cache only (appDataCache.getCategories) for DATABASE dataset  _provisional · code, git_
- **R355** — currentDataSet equals DATABASE and cached categories are null or empty → returns empty HashSet when no cached categories available  _provisional · code, git_
- **R357** — currentDataSet equals MOCK and mockProducts exist → extracts categories from each product in mockProducts collection  _provisional · code, git_
- **R358** — currentDataSet equals MOCK and cached products exist → extracts categories from each product in appDataCache.getProducts()  _provisional · code, git_
- **R356** — currentDataSet equals MOCK → collects categories from mockProducts, cachedProducts, and cachedCategories combined  _provisional · code, git_
- **R359** — currentDataSet equals MOCK and cached categories exist → adds all categories from appDataCache.getCategories() to result set  _provisional · code, git_
- **R360** — selecting individual categories → selects each category randomly from the full list using random.nextInt(categories.size())  _provisional · code, git_
- **R717** — Category#toString() is called → returns the category name, or empty string if name is null  _provisional · code_
- **R361** — updateCategory is called with a category that has no duplicate name → jpa.query_repository — queries all categories to check for duplicates (findAll)  _provisional · code, git_
- **R362** — updateCategory is called with a category that has no duplicate name → returns the saved category instance  _provisional · code, git_
- **R363** — currentDataSet equals DATABASE → jpa.persist_entity — persists category to database via productDataService.updateCategory  _provisional · code, git_
- **R364** — category successfully persisted to database → broadcaster.notify_listeners — refreshes shared cache and broadcasts to all UIs via appDataCache.refreshCategories  _provisional · code, git_
- **R366** — currentDataSet does not equal DATABASE (mock mode) → adds category to in-memory mockCategories collection and refreshes view  _provisional · code, git_
- **R365** — database persist operation throws exception → vaadin.show_notification — displays error notification with exception message  _provisional · code, git_
- **R370** — user is authenticated as ADMIN role → user.authorize_role — verifies user has ADMIN role before allowing category edit operations  _provisional · code, git_

#### draft

- **R371** — draft discard operation fails with exception → logs draft_discard_failed error with userId and exception details  _provisional · code, git_
- **R372** — admin user has a draft and clicks discard button → jpa.persist_entity — saveDraft called with null product to delete draft  _provisional · code, git_
- **R719** — Draft#getProduct() is called → form.extract_values — extracts draft state and converts it to Product representation via toProduct()  _provisional · code_
- **R720** — Draft#getStockCount() is called → returns the stockCount field value  _provisional · code_
- **R721** — Draft#getAvailability() is called → returns the draft's availability field value  _provisional · code_
- **R722** — Draft#getCategories() is called → jpa.query_repository — returns the categories collection associated with this draft  _provisional · code_
- **R723** — Draft#getPrice() is called → jpa.find_by_id — retrieves the price field value from the Draft entity  _provisional · code_

##### restore

- **R306** — Draft instance exists → draft.restore — retrieves the User associated with this Draft (returns the user field)  _corroborated · code, comment, git_
- **R379** — findDraft is called → transaction.begin_scope — executes within transactional boundary (@Transactional annotation)  _provisional · code, git_
- **R381** — multiple drafts exist for user → jpa.delete_entity — removes duplicate draft entities via draftRepository.delete in loop  _provisional · code, git_
- **R383** — admin user with saved draft clicks restore button in DATABASE mode → jpa.query_repository — retrieves draft product entity from database via productDataService.findDraft  _provisional · code, git_
- **R384** — findDraft is called with valid user → jpa.query_repository — retrieves drafts via draftRepository.findByUser query  _provisional · code, git_
- **R387** — checkForDraft is invoked with a username → draft.restore — retrieves previously saved draft for the user and presents it for restoration  _provisional · code, git_
- **R388** — username is provided to checkForDraft → resolves username to User entity via resolveUser  _provisional · code, git_
- **R390** — user is resolved successfully → jpa.query_repository — queries productDataService.findDraft to retrieve draft Product for the user  _provisional · code, git_
- **R392** — draft Product is found for user → logs draft discovery with userId and productName, then invokes showDraftRestoreDialog with user and draftProduct  _provisional · code, git_
- **R393** — admin logs in AND current data set is DATABASE mode → draft.restore — checks for saved drafts for the logged-in admin username  _provisional · code, git_
- **R395** — AboutView is initialized → draft.restore — loads the latest admin message from persistence  _provisional · code, git_
- **R396** — user has no drafts in repository → draft.restore — queries draft repository by user and returns null when empty list is returned  _provisional · code, git_
- **R398** — findDraft called with null user → jpa.query_repository — does NOT invoke draftRepository.findByUser when null user is rejected (verifies repository isolation from invalid input)  _provisional · code, git_
- **R399** — view initialized with message → draft.restore — test creates view with existing message content  _provisional · code, git_
- **R727** — draft product has non-null ID (isEdit branch) → vaadin.bind_field — populate AddProductDialog with draft product data for editing  _provisional · code_
- **R728** — draft product has null ID (new product branch) → product.create — add new product to dataset via AddProductDialog  _provisional · code_
- **R374** — user has multiple drafts → draft.restore — retrieves first draft when user has multiple drafts  _provisional · code, git_
- **R375** — user has multiple drafts → jpa.delete_entity — deletes extra drafts beyond the first one  _provisional · code, git_
- **R376** — user has multiple drafts → jpa.query_repository — queries drafts by user via draftRepository.findByUser  _provisional · code, git_
- **R377** — user has multiple drafts saved → draft.restore — returns the product from the first draft without deleting it  _provisional · code, git_
- **R389** — user resolution returns null → terminates silently without draft check (no restoration attempted)  _provisional · code, git_
- **R397** — test verifies draft.restore behaviour for a single draft → draft.restore — retrieves previously saved draft for a user and returns it as a Product  _provisional · code, git_
- **R400** — draft product exists for user → vaadin.show_notification — displays window dialog with id draft-restore-dialog and caption Draft Found  _provisional · code, git_
- **R402** — new ProductView instance is constructed with remembered DATABASE data set → draft.restore — new view instance restores previously remembered data set state from first view  _provisional · code, git_
- **R725** — ProductView is attached to the UI → draft.restore — restores previously remembered dataset from session or storage  _provisional · code_

##### save

- **R297** — saveDraft called with product name shorter than minimum length → draft.save — replaces short product name with default 'Draft product'  _provisional · code, comment, git_
- **R405** — test execution → verifies NullPointerException is thrown when saveDraft receives null user  _provisional · code, git_
- **R406** — saveDraft called with valid user and product → draft.save — persists draft entity to repository without persisting the associated product  _provisional · code, git_
- **R407** — saveDraft called with valid user and product → jpa.persist_entity — saves draft via draftRepository.save  _provisional · code, git_
- **R408** — saveDraft called with valid user and product → draft entity preserves product name from input product  _provisional · code, git_
- **R409** — saveDraft called with valid user and product → draft entity associates with the calling user  _provisional · code, git_
- **R410** — saveDraft is called → transaction.begin_scope — method executes within transactional boundary (@Transactional)  _provisional · code, git_
- **R415** — saveDraft called with null product parameter and existing drafts found → jpa.delete_entity — removes all found drafts via deleteAll  _provisional · code, git_
- **R416** — Draft constructor is called with Product and User → jpa.persist_entity — initializes Draft entity from Product properties and associates it with User  _provisional · code, git_
- **R417** — saveDraft is called with non-null user → session.store_attribute — logs draft save operation with userId (draft_save_for_user)  _provisional · code, git_
- **R419** — current dataset is DATABASE → draft.save — persists draft product for authenticated user  _provisional · code, git_
- **R432** — draft product restored to dialog → draft.save — deletes draft from database by calling saveDraft with null, clearing saved state after restore  _provisional · code, git_
- **R404** — saveDraft called with null user parameter → draft.save — does not persist draft when user is null (save never called on draftRepository)  _provisional · code, git_
- **R412** — category is deleted via deleteCategory → jpa.query_repository — retrieves all drafts via draftRepository.findAll() to check for category references  _provisional · code, git_
- **R414** — saveDraft called with null product parameter → jpa.query_repository — retrieves existing drafts via findByUser  _provisional · code, git_
- **R420** — draft save succeeds → logs draft autosave success with user ID  _provisional · code, git_
- **R421** — draft save throws exception → logs draft autosave failure with user ID and exception  _provisional · code, git_
- **R422** — current data set is not DATABASE → draft save is skipped — no callback is configured  _provisional · code, git_
- **R423** — user is not authenticated (resolveCurrentUser returns null) → draft save is skipped silently — no operation performed  _provisional · code, git_
- **R424** — 'Add Product' button is clicked and user is not logged in → user.authorize_role — displays warning notification and hides button when user attempts to add product without being logged in  _provisional · code, git_
- **R425** — Edit Product button clicked → draft.save — configures draft save capability on the edit product dialog  _provisional · code, git_
- **R427** — draft references the category being deleted → jpa.persist_entity — saves the draft after removing the category reference via draftRepository.save()  _provisional · code, git_
- **R429** — draft.save called with product having name longer than 200 characters → jpa.persist_entity — draft is saved to repository with truncated product name  _provisional · code, git_
- **R430** — saveDraft called with null product parameter → jpa.persist_entity — does not save any new draft (save is never called)  _provisional · code, git_
- **R730** — Draft entity exists → draft.save — Draft stores editable product properties including stockCount without affecting live version  _provisional · comment_
- **R731** — Draft instance exists → draft.save — associates a Draft with a single User (the Draft is tied to one user who is editing it)  _provisional · comment_
- **R732** — Draft instance creation → Draft entity is associated with a single User and contains editable properties of a Product  _provisional · comment_
- **R733** — user edits product draft → draft.save — persists draft state including availability without affecting live product version  _provisional · comment_
- **R734** — Draft entity exists in the system → draft.save — Draft persists editable product properties (including price) for a user without affecting the live Product version  _provisional · comment_
- **R735** — Draft is being edited by a user → draft.save — allows modification of Draft properties (including availability) without affecting the live Product version  _provisional · comment_
- **R736** — Draft entity is persisted or updated → draft.save — Draft allows users to make changes to a product without affecting the live version until they choose to publish it  _provisional · comment_
- **R737** — Draft entity exists → draft.save — Draft persists editable product properties (productName among them) without affecting live Product until publish  _provisional · comment_
- **R739** — Draft entity is being edited by a user → draft.save — Draft allows users to make changes to product properties without affecting the live version until they choose to publish  _provisional · comment_
- **R740** — Draft is being edited by user → draft.save — Draft entity allows user to modify product categories without affecting live Product until publish  _provisional · comment_
- **R741** — Draft entity is being edited → draft.save — Draft allows users to make changes to product properties without affecting the live version until publish  _provisional · comment_
- **R742** — user edits product properties → draft.save — Draft persists editable product properties (name, price, categories, stock, availability) without affecting the live Product version  _provisional · comment_
- **R743** — user modifies product stock count in draft form → draft.save — allows user to edit stockCount property without affecting live Product until publish  _provisional · comment_
- **R745** — ProductDataService test suite execution → verifies draft lifecycle operations (save, find, duplicate cleanup) alongside product CRUD and category CRUD  _provisional · comment_

#### filter

- **R433** — availability filter value changes → product.search — stores the selected Availability value in availabilityFilter, then invokes applyFilters()  _provisional · code, git_
- **R434** — category filter value changes → product.search — stores the selected Category value in categoryFilter, then invokes applyFilters()  _provisional · code, git_
- **R435** — product name filter value changes → product.search — trims the input value and stores it in nameFilter, then invokes applyFilters()  _provisional · code, git_
- **R436** — stock minimum filter value changes → product.search — parses the input as positive integer and stores it in stockMinFilter, then invokes applyFilters()  _provisional · code, git_

#### message

- **R749** — Message has null dateStamp → message.format_timestamp returns empty string when dateStamp is null  _provisional · code_
- **R750** — Message has non-null dateStamp → message.format_timestamp formats dateStamp using medium localized date-time style  _provisional · code_
- **R438** — Message#getDateStamp() is called → returns the LocalDateTime dateStamp field value for the Message entity  _provisional · code, git_
- **R753** — Message entity is queried for About view display → message.receive — Message entities with dateStamp are retrieved for display (newest shown in About view)  _provisional · comment_

##### send

- **R309** — admin saves message in AboutView editor → broadcaster.notify_listeners — broadcasts MESSAGE entity change to all UIs via AppDataBroadcaster  _corroborated · code, comment, git_
- **R310** — admin saves message in AboutView editor → validator.check_constraint — sanitizes user input with JSoup via SanitizationUtil.sanitizeHtml to prevent XSS  _provisional · code, comment, git_
- **R441** — admin saves message in AboutView editor → jpa.persist_entity — updates message via messageService.updateMessage  _provisional · code, comment, git_
- **R442** — admin saves message in AboutView editor → form.extract_values — extracts and trims value from adminsNoteField  _provisional · code, git_
- **R445** — updateMessage is called → logs message persistence event with messageId and message length  _provisional · code, git_
- **R446** — mock data generation for system messages → message.send — returns fixed system update message text  _provisional · code, git_
- **R447** — updateMessage is called with a message string → message.send — persists the message to the database with the current timestamp  _provisional · code, git_
- **R449** — admin saves message in AboutView editor → form.populate_fields — updates adminsNote caption with formatted timestamp and value with saved message  _provisional · code, git_
- **R443** — updateMessage is called → jpa.persist_entity — saves a Message entity via the repository  _provisional · code, git_
- **R444** — updateMessage is called → transaction.commit_changes — persists changes within a transactional boundary (@Transactional annotation)  _provisional · code, git_
- **R756** — admin saves changes to note → message.send — persists note changes via MessageService  _provisional · comment_

#### product

- **R715** — caller requests product name → returns the productName field value  _provisional · code_
- **R747** — Product entity structure → product entity maintains name, price, stock count, and availability status attributes  _provisional · comment_
- **R748** — Product-category relationship → product entity supports many-to-many relationship with categories (Books, Electronics, etc.)  _provisional · comment_
- **R437** — generating a mock name → concatenates a random word from word1 array, a space, and a random word from word2 array  _provisional · code, git_
- **R757** — product belongs to categories → product can belong to multiple categories (Books, Electronics, etc.)  _provisional · comment_
- **R758** — product entity model → product entity supports multiple category assignment (many-to-many relationship)  _provisional · comment_
- **R452** — products parameter contains product with non-null categories → collects categories from products — iterates products, retrieves categories collection from each, aggregates into set  _provisional · code, git_
- **R299** — category exists and is referenced by drafts → jpa.query_repository — retrieves all drafts and filters those containing the category  _corroborated · code, git_
- **R474** — product.delete called with non-existent product ID → jpa.find_by_id — queries repository to check product existence before deletion  _provisional · code, git_
- **R475** — product.delete called with non-existent product ID → jpa.delete_entity — does not invoke repository delete when product is not found  _provisional · code, git_
- **R485** — deleteCategory called with ID not found in repository → jpa.find_by_id — queries categoryRepository.findById to check existence  _provisional · code, git_
- **R486** — deleteProduct called with id that does not exist in database → jpa.find_by_id — queries repository by id and returns null when product not found  _provisional · code, git_
- **R489** — category has been removed from all products and drafts → jpa.delete_entity — deletes the category entity via categoryRepository.delete()  _provisional · code, git_
- **R490** — deleteCategory called with ID not found in repository → jpa.delete_entity — does not invoke categoryRepository.delete when entity is absent  _provisional · code, git_
- **R478** — category is deleted via deleteCategory → jpa.query_repository — retrieves all products via productRepository.findAll() to check for category references  _provisional · code, git_
- **R479** — category is deleted via deleteCategory → jpa.find_by_id — retrieves the category to delete via categoryRepository.findById()  _provisional · code, git_
- **R480** — deleteProduct called with null id → jpa.find_by_id — validates id is non-null via Objects.requireNonNull before repository access  _provisional · code, git_
- **R487** — product not found in repository → validation.reject_input — logs warning with product_not_found event and productId before throwing exception  _provisional · code, git_
- **R488** — product references the category being deleted → jpa.persist_entity — saves the product after removing the category reference via productRepository.save()  _provisional · code, git_
- **R767** — product.fetch_by_id — retrieving a product by its identifier → jpa.find_by_id — retrieves product entity by primary key via repository  _provisional · code_
- **R768** — product.fetch_by_id — retrieving a product by its identifier → transaction.begin_scope — executes within read-only transactional boundary  _provisional · code_
- **R771** — product.fetch_by_id — identifier parameter is null → validator.check_constraint — validates identifier is non-null via Objects.requireNonNull  _provisional · code_
- **R769** — product.fetch_by_id — retrieving a product by its identifier → logs product fetch operation with identifier to INFO level  _provisional · code_
- **R491** — mock price generation → generates random price between 5.0 and 29.9 (BigDecimal from random int 50–299 divided by 10)  _provisional · code, git_
- **R492** — generating a random set of categories for a product → selects between min and (min+max-0) categories randomly from the provided category list, returning them as a Set to ensure uniqueness  _provisional · code, git_
- **R300** — getAllCategories is called → jpa.query_repository — retrieves all categories from the repository via findAll  _corroborated · code, git_
- **R315** — availability filter is set to null → product.list — clearing the availability filter shows all products (3 products from mock dataset)  _corroborated · code, comment, git_
- **R318** — test setup for ProductViewFilterTest → product.list — configures mock to return test product set (Book A €12.99 AVAILABLE stock 5 Books; Gadget B €99.00 COMING stock 0 Electronics; Book C €7.50 DISCONTINUED stock 2 Books+Electronics)  _corroborated · code, comment, git_
- **R499** — caller requests cached categories → cache.return_snapshot — returns immutable snapshot of categories from atomic reference  _corroborated · code, comment_
- **R500** — caller requests cached product list → returns immutable snapshot from AtomicReference — always sees consistent state even during refresh  _provisional · code, comment_
- **R494** — getAllProducts is called → jpa.query_repository — delegates to productRepository.findAll() to retrieve all products  _provisional · code, git_
- **R496** — filters applied → updates pie chart visualization with the filtered product set  _provisional · code, git_
- **R498** — creating a list of products → generates exactly 100 product instances by iterating and delegating to createProduct  _provisional · code, git_
- **R502** — findCategoriesByIds is called → transaction.begin_scope — executes within a read-only transactional boundary  _provisional · code, git_
- **R503** — for each ID in the input set → jpa.find_by_id — retrieves category entity by primary key from repository  _provisional · code, git_
- **R504** — method is invoked with a set of IDs → logs the count of category IDs being fetched with key 'categories_fetch_by_ids'  _provisional · code, git_
- **R505** — grid data provider is a ListDataProvider → vaadin.render_grid — applies filter predicate to grid's ListDataProvider to display filtered product collection  _provisional · code, git_
- **R506** — grid data provider is ListDataProvider → product.list — retrieves filtered product collection from grid's ListDataProvider by streaming items and applying all filters  _provisional · code, git_
- **R507** — grid does not use ListDataProvider → product.list — returns current products without filtering (fallback path)  _provisional · code, git_
- **R509** — test execution → verifies that getAllProducts delegates to repository.findAll() exactly once  _provisional · code, git_
- **R510** — testing product retrieval with empty repository → product.list — verifies that service returns empty collection when repository contains no products  _provisional · code, git_
- **R511** — availability filter is set to null → vaadin.render_grid — grid renders all products when filter value is null (realises the show-all contract)  _provisional · code, git_
- **R779** — currentDataSet equals DATABASE → product.list — retrieves products from appDataCache  _provisional · code_
- **R780** — currentDataSet does not equal DATABASE → product.list — returns mock products  _provisional · code_
- **R787** — first item exists in products grid → verifies grid contains at least one Product item at index 0  _provisional · code_
- **R775** — concurrent reads during refresh → cache.thread_safe_read — readers always see a consistent, immutable snapshot even while a refresh is in progress (via AtomicReference)  _provisional · comment_
- **R784** — mock data set contains Book A (12.99 €, AVAILABLE, stock 5, Books), Gadget B (99.00 €, COMING, stock 0, Electronics), Book C (7.50 €, DISCONTINUED, stock 2, Books+Electronics) → product.list — test operates on three-product mock data set with known name, price, availability, stock, and category attributes  _provisional · comment_
- **R786** — test execution against MOCK data set → product.list — grid displays collection of three products (Book A €12.99 AVAILABLE stock 5 Books; Gadget B €99.00 COMING stock 0 Electronics; Book C €7.50 DISCONTINUED stock 2 Books+Electronics)  _provisional · comment_
- **R495** — getAllProducts is called → product.list — returns collection containing all products from repository  _provisional · code, git_
- **R497** — filters applied → logs filter state (name, price range, availability, stock minimum, category) at debug level  _provisional · code, git_
- **R773** — product categorisation is needed → product.list — categories label products into logical groups (Books, Electronics, etc.)  _provisional · comment_
- **R776** — concurrent access to cached products → thread-safety achieved via AtomicReference — readers always see consistent immutable snapshot even while refresh is in progress  _provisional · comment_
- **R781** — ProductView implementation completeness → ProductView provides dummy/placeholder implementation (not production-ready)  _provisional · comment_
- **R783** — CategoryView data source → product.list — supports toggling between mock data and database data for category display (stated in class-level comment)  _provisional · comment_
- **R785** — ProductView filtering tests execute → product.list — test operates on MOCK data set containing three products (Book A €12.99 AVAILABLE stock 5 Books; Gadget B €99.00 COMING stock 0 Electronics; Book C €7.50 DISCONTINUED stock 2 Books+Electronics)  _provisional · comment_
- **R788** — product price is requested → jpa.find_by_id — retrieves the price field value from the Product entity  _provisional · code_
- **R321** — category filter is set to 'Books' → product.search — filters products by category (Books category yields products with Books in their category set)  _corroborated · code, comment, git_
- **R323** — UI filter set to Electronics category → product.search — returns exactly two products (Gadget B and Book C) when Electronics category is selected  _corroborated · code, comment, git_
- **R334** — minimum price filter is set to '50' → product.search — setting minimum price to 50 filters the product list to one item (Gadget B at 99.00 €)  _corroborated · code, comment, git_
- **R336** — priceMinFilter is set to "2" on mock dataset (Book A 12.99, Gadget B 99.00, Book C 7.50) → product.search — returns exactly two products (Book A and Gadget B) when minimum price is 2, excluding Book C at 7.50  _corroborated · code, comment, git_
- **R522** — product has multiple categories → product.search — matches products with any category in their category set (Book C with {Books, Electronics} matches Books filter)  _corroborated · code, comment_
- **R526** — name filter set to 'Book' AND availability filter set to AVAILABLE → product.search — returns only products matching both name substring 'Book' and availability AVAILABLE (Book A from mock data set)  _corroborated · code, comment_
- **R322** — availability filter set to DISCONTINUED → vaadin.bind_field — availability filter binds to Availability.DISCONTINUED value  _provisional · code, comment, git_
- **R320** — availability filter set to COMING → product.search — filter products by availability status COMING, yielding only products with COMING availability  _provisional · code, comment, git_
- **R327** — product grid filtering by name and availability → product.search — filters products by name substring match AND availability status (both criteria must match)  _provisional · code, comment, git_
- **R329** — product name filter is set to a substring value → product.search — filters product grid by name substring match (case-sensitive)  _provisional · code, comment, git_
- **R331** — price max filter set to 2 → product.search — filters products to those with price <= threshold (12.99 and 7.50 pass; 99.00 does not)  _provisional · code, comment, git_
- **R333** — minimum price filter is cleared (set to empty string) after having a previous value → product.search — clearing the minimum price filter restores the full product list (all three products shown)  _provisional · code, comment, git_
- **R337** — price range filter with both min and max values set → product.search — filters products by combined minimum and maximum price boundaries (10–50 range)  _provisional · code, comment, git_
- **R339** — stock minimum filter is set to a numeric threshold → product.search — filters products by minimum stock level (excludes products with stock below threshold)  _provisional · code, comment, git_
- **R513** — user clears all product search filters → vaadin.bind_field — clears all UI filter fields (nameFilterField, priceMinField, priceMaxField, availabilityComboBox, stockMinField, categoryComboBox)  _provisional · code, git_
- **R515** — product name filter is non-empty → product.search — filters products by name using case-insensitive substring match  _provisional · code, git_
- **R516** — minimum price filter is set → product.search — filters products by minimum price (inclusive)  _provisional · code, git_
- **R517** — maximum price filter is set → product.search — filters products by maximum price (inclusive)  _provisional · code, git_
- **R518** — availability filter is set → product.search — filters products by availability status (exact match)  _provisional · code, git_
- **R519** — minimum stock filter is set → product.search — filters products by minimum stock count  _provisional · code, git_
- **R520** — category filter is set and product has categories → product.search — filters products by category name (exact match on at least one category)  _provisional · code, git_
- **R793** — test executes against MOCK data set → product.search — operates on three-product test data set: Book A (AVAILABLE, 12.99€, stock 5, Books), Gadget B (COMING, 99.00€, stock 0, Electronics), Book C (DISCONTINUED, 7.50€, stock 2, Books+Electronics)  _provisional · comment_
- **R514** — user clears all product search filters → product.search — applies filters after clearing (calls applyFilters() to refresh product list with no filters active)  _provisional · code, git_
- **R521** — category filter is set and product has no categories → product.search — rejects products with no categories when category filter is active  _provisional · code, git_
- **R523** — category filter is set to null → vaadin.render_grid — grid component re-renders to show all products when filter is cleared  _provisional · code, git_
- **R524** — test setup with all filters active (name='Book A', priceMin=10, priceMax=20, availability=AVAILABLE, stockMin=3, category=Books) → product.search — filters applied to product grid narrow result set to products matching all criteria  _provisional · code, git_
- **R525** — ProductView grid has both category filter set to 'Electronics' and stock minimum filter set to '1' → product.search — filters grid to products matching both category Electronics AND stock >= 1  _provisional · code, git_
- **R795** — ProductView filter test context → product.search — test suite operates on mock dataset with three products (Book A 12.99€ AVAILABLE stock 5 Books; Gadget B 99.00€ COMING stock 0 Electronics; Book C 7.50€ DISCONTINUED stock 2 Books+Electronics)  _provisional · comment_
- **R796** — ProductView filtering logic under test → product.search — test validates filtering behaviour against mock dataset (Book A, Gadget B, Book C)  _provisional · comment_
- **R799** — ProductView filtering logic operates on the MOCK data set → product.search — test setup provides three products with known stock values (Book A stock 5, Gadget B stock 0, Book C stock 2) for filtering verification  _provisional · comment_
- **R534** — product entity model → product entity maintains name, price, stock count, and availability attributes  _provisional · code, comment_
- **R302** — category ID is not null and category exists → jpa.persist_entity — explicitly saves updated category (redundant but easier to test than implicit save)  _provisional · code, git_
- **R535** — updateCategory called with a different instance of an existing category (same ID and name) → jpa.find_by_id — retrieves the existing category instance by ID  _provisional · code, git_
- **R537** — currentDataSet does not equal DATABASE → vaadin.render_grid — updates grid display with mockProducts items  _provisional · code, git_
- **R538** — currentDataSet does not equal DATABASE → vaadin.render_grid — updates pie chart with mockProducts data via updatePieChart  _provisional · code, git_
- **R541** — currentDataSet is DATABASE and update succeeds → ui.push_update — refreshes shared cache and broadcasts to all UIs via appDataCache.refreshCategoriesAndProducts to ensure category references stay consistent  _provisional · code, git_
- **R542** — currentDataSet is DATABASE and update succeeds → session.store_attribute — stores edited category name in pendingSelectionName so broadcast refresh re-selects it instead of jumping to first tab  _provisional · code, git_
- **R544** — updateProduct is called with a product → product.update — returns the same product instance after saving  _provisional · code, git_
- **R546** — a different category with the same name already exists → validation.reject_input — rejects category update when another category has the same name  _provisional · code, git_
- **R547** — category ID is not null → jpa.find_by_id — retrieves existing category by ID or throws exception if not found  _provisional · code, git_
- **R548** — category ID is not null and category exists → jpa.merge_entity — updates existing category name and persists changes  _provisional · code, git_
- **R550** — category not found for update → logs category_not_found_for_update warning with category ID  _provisional · code, git_
- **R553** — product.update is called → logs product persistence operation with product ID  _provisional · code, git_
- **R554** — product.update is called AND product ID is null → jpa.persist_entity — creates new product via repository save  _provisional · code, git_
- **R555** — product.update is called AND product ID is not null → jpa.find_by_id — retrieves existing product by ID  _provisional · code, git_
- **R556** — product.update is called AND product ID is not null AND product exists → jpa.merge_entity — updates existing product state via updateFrom method  _provisional · code, git_
- **R558** — currentDataSet equals DATABASE → jpa.merge_entity — updates product via productDataService.updateProduct  _provisional · code, git_
- **R559** — currentDataSet equals DATABASE → jpa.persist_entity — resolves product categories to managed Hibernate entities to avoid transient reference errors  _provisional · code, git_
- **R561** — current dataset is DATABASE and product has categories → jpa.merge_entity — resolves managed category entities before persisting product  _provisional · code, git_
- **R562** — current dataset is DATABASE → jpa.merge_entity — persists product update via productDataService  _provisional · code, git_
- **R565** — currentDataSet is DATABASE → jpa.merge_entity — delegates category update to productDataService.updateCategory  _provisional · code, git_
- **R567** — currentDataSet is not DATABASE (mock data mode) → form.extract_values — finds and replaces category in mockCategories list using original reference for identity matching (mock categories have no ID), then refreshes view with updated category  _provisional · code, git_
- **R570** — stock count field contains value → form.extract_values — trims whitespace from stock count field and parses as integer  _provisional · code, git_
- **R573** — updateCategory called with category whose name is null → jpa.persist_entity — does not call save on categoryRepository when null name is rejected  _provisional · code, git_
- **R578** — test setup for draft auto-save verification → product.update — mocks productDataService.updateProduct to return the argument (echo behaviour)  _provisional · code, git_
- **R579** — user has ADMIN role and save button is clicked after editing → product.update — updates existing product with modified values  _provisional · code, git_
- **R800** — product price is modified → jpa.merge_entity — updates the price field of the Product entity  _provisional · code_
- **R801** — product update operation → form.extract_values — reads product name from input and applies to target product  _provisional · code_
- **R802** — product name is updated → jpa.merge_entity — updates the productName field of the Product entity  _provisional · code_
- **R803** — edit dialog callback fires AND original product found in grid → product.update — update existing product in dataset and UI components (grid, pieChart)  _provisional · code_
- **R804** — draft has null id (not isEdit branch) → form.populate_fields — opens AddProductDialog in create mode with draft product data  _provisional · code_
- **R539** — current dataset is not DATABASE (mock mode) and product found → vaadin.render_grid — updates grid display with modified mock products  _provisional · code, git_
- **R540** — current dataset is not DATABASE (mock mode) and product found → updates pie chart with modified mock products  _provisional · code, git_
- **R543** — updateProduct is called with a product → jpa.persist_entity — saves the product entity to the database via repository  _provisional · code, git_
- **R545** — Product availability needs to be changed → product.update — setter allows modification of Product availability status  _provisional · code, git_
- **R551** — product.update is called → validation.reject_input — rejects null product parameter  _provisional · code, git_
- **R552** — product.update is called → validation.reject_input — rejects null product name  _provisional · code, git_
- **R557** — product.update is called AND product ID is not null AND product does not exist → validation.reject_input — throws IllegalArgumentException when product not found  _provisional · code, git_
- **R566** — currentDataSet is DATABASE and update fails → vaadin.show_notification — displays error notification to user with exception message  _provisional · code, git_
- **R568** — current data set is not DATABASE (mock data) → vaadin.render_grid — refreshes view with updated mock categories and selects edited category by name  _provisional · code, git_
- **R572** — duplicate name detected during category update → jpa.find_by_id — does NOT retrieve the category being updated (early rejection before fetch)  _provisional · code, git_
- **R575** — updateCategory called with null argument → jpa.persist_entity — prevents repository save operation when null is rejected (verifies save never called)  _provisional · code, git_
- **R865** — current dataset is DATABASE and product persisted successfully → logs product persistence success with product ID and name  _provisional · code, git_

##### create

- **R312** — all validation passes → product.create — returns validated Product object ready for persistence or update  _corroborated · code, comment, git_
- **R313** — test setup requires mock product data → creates three test products with distinct attributes for UI filter testing  _provisional · code, comment, git_
- **R458** — product.create invoked with mock dataset active → productDataService.findCategoriesByIds is NOT called — category lookup is skipped when mock dataset is active  _provisional · code, git_
- **R459** — product.create invoked with mock dataset active → productDataService.updateProduct is NOT called — product update is skipped when mock dataset is active  _provisional · code, git_
- **R461** — user clicks Save button in product add dialog after filling valid data → productDataService.saveDraft is never called when save completes normally  _provisional · code, git_
- **R462** — converting a Draft to Product → form.extract_values — extracts draft field values (id, name, price, categories, stock, availability) and populates a Product entity  _provisional · code, git_
- **R465** — all validation passes and editingProduct is null → product.create — creates new product instance  _provisional · code, git_
- **R468** — Save button clicked on mock dataset → jpa.persist_entity — updateCategory service method is NOT called when mock dataset is active  _provisional · code, git_
- **R469** — user clicks Add Product button → product.create — opens a dialog window for product entry  _provisional · code, git_
- **R453** — creating a mock product → product.create — creates a Product instance with generated name, price, random availability, conditional stock count, and assigned categories  _provisional · code, git_
- **R454** — creating a mock product → assigns a generated name to the product  _provisional · code, git_
- **R455** — creating a mock product → assigns a generated price to the product  _provisional · code, git_
- **R456** — creating a mock product → assigns a random availability status (selected from all Availability enum values)  _provisional · code, git_
- **R457** — creating a mock product → assigns 1-2 categories to the product from the provided category list  _provisional · code, git_
- **R463** — creating each product → assigns each product to a category from the provided list  _provisional · code, git_
- **R464** — product availability is AVAILABLE → assigns a random stock count (0-522) when the product is available  _provisional · code, git_
- **R470** — user fills minimal fields (Product Name and Price) and clicks Save → product.create — accepts minimal product data (name and price) for product creation  _provisional · code, git_
- **R762** — constructing a Product from another Product instance → jpa.persist_entity — creates a copy by transferring id, version, and other attributes from the source Product  _provisional · code_

#### user

- **R342** — verifying a user's password → spring_security.encode_password — uses Spring Security PasswordEncoder to match raw password against stored hash  _corroborated · code, comment, git_
- **R582** — UserServiceImpl implements UserService → spring_security.load_userdetails — provides user lookup mechanism for Spring Security authentication (uses Spring Data JPA repository and password encoder)  _corroborated · code, comment_
- **R585** — LoginChangeEvent with isLoggedIn=true received → navigation.restrict_view — Add Product button becomes visible after login  _provisional · code, git_
- **R591** — guest user identity is needed → user.authenticate — creates guest user identity with fixed ID, name 'Guest', and authenticated=false  _provisional · code, git_
- **R593** — username is non-null, non-empty, non-whitespace, and not guest → filter.check_authentication — returns true indicating user is logged in  _provisional · code, git_
- **R594** — MainView attaches to UI in production environment → user.authenticate — authentication is already initialized by AppUI.init() calling ensureAuthenticationInitialized() before attach  _provisional · code, git_
- **R595** — MainView attaches to UI in test environment → user.authenticate — authentication is already initialized by SecurityContextHolder configuration in test setUp  _provisional · code, git_
- **R596** — user is logged in and clicks login toggle → user.authenticate — logs user out as guest and refreshes login status display  _provisional · code, git_
- **R597** — login button is clicked AND username is provided → user.authenticate — resolves the selected username to an existing user entity from the database  _provisional · code, git_
- **R601** — username is null or contains only whitespace → user.authenticate — defaults missing username to guest identifier (GUEST_USER_ID constant)  _provisional · code, git_
- **R603** — user authentication state changes → vaadin.bind_field — updates user label text to reflect current user state  _provisional · code, git_
- **R604** — user chooses guest login → spring_security.load_userdetails — synchronises MDC logging context from guest authentication  _provisional · code, git_
- **R612** — test execution setup → user.authenticate — simulates user login with USER role via LoginChangeEvent  _provisional · code, git_
- **R613** — user logs in with ADMIN role → vaadin.bind_field — edit-category button becomes visible when admin authenticates  _provisional · code, git_
- **R615** — CategoryView receives LoginChangeEvent with authenticated=true → vaadin.navigate_view — add-category button becomes visible when user logs in  _provisional · code, git_
- **R616** — cancel button clicked in add product dialog → verifies productDataService.saveDraft is never called with any arguments  _provisional · code, git_
- **R617** — test setup for draft auto-save verification → user.authenticate — mocks userService to return known admin user for authentication  _provisional · code, git_
- **R623** — user logs in as ADMIN role and product was already selected before login → ui.edit_product_button_visibility — edit button becomes visible when admin login occurs with pre-existing product selection  _provisional · code, git_
- **R814** — password verification with incorrect password → user.authenticate — verifies password 'wrong' against user with hash of 'admin' returns false  _provisional · code_
- **R586** — ProductView test execution → vaadin.validate_binder — test verifies Add Product button visibility transitions correctly on login state change  _provisional · code, git_
- **R592** — before MainView attaches → user.authenticate — ensures a valid authentication context exists (prevents MainView from mixing UI setup with security concerns)  _provisional · code, git_
- **R605** — test setup for MainView UI unit tests → user.authenticate — stubs UserService.verifyPassword to always return true for test scenarios  _provisional · code, git_
- **R610** — LoginChangeEvent fired with isLoggedIn=true → user.authenticate — view responds to login state change by updating UI element visibility  _provisional · code, git_
- **R611** — user is authenticated via LoginChangeEvent with USER role → user.authenticate — simulates login by firing LoginChangeEvent with username and role  _provisional · code, git_
- **R614** — user login state changes to logged-in → vaadin.show_notification — makes Add Category button visible when user becomes authenticated  _provisional · code, git_
- **R618** — test execution for draft auto-save verification → user.authenticate — triggers login change event with admin credentials  _provisional · code, git_
- **R619** — test setup phase → user.authenticate — simulates admin login via LoginChangeEvent with admin role  _provisional · code, git_
- **R620** — draft save triggered on detach → user.authenticate — verifies admin user credentials via userService.findByUsername  _provisional · code, git_
- **R621** — user switches to DATABASE data set and logs in as admin → user.authenticate — verifies admin credentials and establishes authenticated session via onLoginChange  _provisional · code, git_
- **R622** — login state changes → user.authenticate — handles login change event with username and role  _provisional · code, git_
- **R811** — user.authenticate is invoked → spring_security.encode_password — hashes password with BCrypt encoder  _provisional · code_
- **R806** — password verification operation → spring_security.encode_password — verifies password using encoding/hashing (realises user.authenticate)  _provisional · comment_
- **R808** — User entity represents application user → user.authenticate — User entity supports authentication logic (users can log in to the system)  _provisional · comment_
- **R809** — User entity is used in authentication flow → user.authenticate — User entity represents users who can log in to the system with different roles (GUEST, USER, ADMIN)  _provisional · comment_
- **R810** — User entity is defined → user.authenticate — User entity supports authentication logic (users can log in to the system)  _provisional · comment_
- **R813** — VaadinSession is not available in unit test environment → vaadin.fallback_to_threadlocal — uses SecurityContextHolder directly as fallback when VaadinSession is absent  _provisional · comment_
- **R655** — User copy constructor is invoked → jpa.persist_entity — creates a defensive copy of User entity by copying all fields (id, username, passwd, role, version)  _provisional · code, git_
- **R303** — constructor invoked with userId parameter → validates userId is non-null via Objects.requireNonNull  _provisional · code, git_
- **R832** — creating an authenticated user identity → constructs UserIdentity with userId, displayName, and authenticated flag set to true  _provisional · code_
- **R659** — actor is admin and target user is not self → validation.sanitize_html — sanitizes username before logging and display  _provisional · code, git_
- **R660** — actor is admin and target user is not self → jpa.delete_entity — removes user entity via userService.removeUser  _provisional · code, git_
- **R662** — actor is admin and target user is not self and deletion succeeds → ui.push_update — refreshes shared cache and broadcasts update to all connected UIs  _provisional · code, git_
- **R666** — actor is admin and target user is not self and deletion fails → vaadin.render_grid — refreshes grid to restore consistent state after failure  _provisional · code, git_
- **R672** — delete action is triggered on user management UI → test verifies userService.removeUser is called when delete is triggered  _provisional · code, git_
- **R673** — delete button clicked for a user → user.delete — clicking delete button calls removeUser on userService with the user's ID  _provisional · code, git_
- **R661** — actor is admin and target user is not self and deletion succeeds → logging.audit_delete — logs user deletion event with targetUserId and username  _provisional · code, git_
- **R663** — actor is admin and target user is not self and deletion succeeds → vaadin.show_notification — displays success notification with deleted username  _provisional · code, git_
- **R664** — actor is admin and target user is not self and deletion fails → logging.audit_failure — logs deletion failure with targetUserId and error message  _provisional · code, git_
- **R665** — actor is admin and target user is not self and deletion fails → vaadin.show_notification — displays error notification with failure message  _provisional · code, git_
- **R834** — delete button clicked for non-current user → user.delete — delete button is enabled for non-current user  _provisional · code_
- **R840** — UserServiceImpl exists → jpa.query_repository — uses Spring Data JPA repository for persistence operations  _provisional · comment_
- **R835** — method executes → transaction.begin_scope — operates within read-only transaction boundary  _provisional · code_
- **R836** — method is called → logs user fetch operation with userId parameter  _provisional · code_
- **R841** — caller requests display name for user identity → returns the displayName field value  _provisional · code_
- **R681** — caller requests user collection → jpa.query_repository — retrieves cached users from in-memory snapshot via AtomicReference  _corroborated · code, comment_
- **R682** — user.list is invoked → jpa.query_repository — executes repository findAll() query to fetch all user entities  _provisional · code, git_
- **R683** — userService is null → returns empty list when userService dependency is unavailable  _provisional · code, git_
- **R684** — iterating users from userService.getAllUsers() → jpa.query_repository — retrieves all users via userService  _provisional · code, git_
- **R688** — username passes all validation checks → normalises username by trimming whitespace before adding to result  _provisional · code, git_
- **R689** — user has admin role and user role is null → displays empty string for null role values in role column  _provisional · code, git_
- **R690** — user data change broadcast received and UI instance exists → user.list — retrieves current user collection from appDataCache  _provisional · code, git_
- **R693** — test setup for UserManagementView → user.list — configures mock to return three users (admin, regular user, guest) when getAllUsers is called  _provisional · code, git_
- **R842** — grid is not null → user.list — retrieves all users from userService and displays them in the grid  _provisional · code_
- **R843** — grid is not null → jpa.query_repository — queries all users via userService.getAllUsers()  _provisional · code_
- **R844** — grid is not null → vaadin.render_grid — populates grid component with user collection via setItems()  _provisional · code_
- **R676** — user has admin role → sanitizes username HTML before display in grid column  _provisional · code, git_
- **R677** — user has admin role → provides role change UI via ComboBox component in change-role column  _provisional · code, git_
- **R678** — user has admin role → provides delete action UI via button component in actions column  _provisional · code, git_
- **R679** — user has admin role → refreshes grid data by invoking refreshGrid after layout construction  _provisional · code, git_
- **R685** — user in collection is null → filters out null user entries  _provisional · code, git_
- **R686** — user.getUsername() returns null → filters out users with null username  _provisional · code, git_
- **R687** — user.getUsername() is whitespace-only or empty after trimming → filters out users with empty or whitespace-only usernames  _provisional · code, git_
- **R847** — concurrent access to user snapshot → thread-safety achieved via AtomicReference — readers always see consistent immutable snapshot even during refresh  _provisional · comment_
- **R696** — LoginChangeEvent is received by HelloView → logs the login state change with username and logged-in status  _provisional · code, git_
- **R697** — user login state changes → logs login change event with logged-in status and username  _provisional · code, git_
- **R698** — LoginChangeEvent received → vaadin.access_ui_thread — responds to login change event by checking role and conditionally rebuilding view  _provisional · code, git_
- **R699** — user is logged in (event.isLoggedIn() is true) → navigation.restrict_view — makes add category button visible when user is logged in  _provisional · code, git_
- **R700** — user is not logged in (event.isLoggedIn() is false) → navigation.restrict_view — hides add category button when user is not logged in  _provisional · code, git_
- **R701** — user is logged in as admin AND a category is selected → user.authorize_role — makes edit category button visible only when user has admin role and category is selected  _provisional · code, git_
- **R702** — user is not admin OR no category is selected → user.authorize_role — hides edit category button when user lacks admin role or no category is selected  _provisional · code, git_
- **R694** — user login state changes (LoginChangeEvent received) → logs login state change with username and logged-in status  _provisional · code, git_
- **R695** — user login state changes (LoginChangeEvent received) → spring_security.check_authority — evaluates user role (ADMIN) from login event to control UI element visibility  _provisional · code, git_
- **R347** — user data changes → ui.push_update — responds to user entity changes by refreshing the user grid display  _corroborated · code, comment, git_
- **R709** — updateUser is invoked → jpa.query_repository — uses Spring Data JPA repository for persistence operations  _corroborated · code, comment_
- **R704** — administrator changes another user's role successfully → jpa.merge_entity — calls userService.updateUser(user) to persist role change  _provisional · code, git_
- **R706** — administrator changes another user's role successfully → ui.push_update — refreshes shared cache (appDataCache.refreshUsers()) and broadcasts to all UIs  _provisional · code, git_
- **R711** — user data changes → broadcaster.register_listener — subscribes to user entity change notifications  _provisional · code, git_
- **R856** — User entity username field is updated → user.update — assigns new username value to User entity field  _provisional · code_
- **R857** — user role assignment is requested → jpa.merge_entity — updates the user's role field in the entity state  _provisional · code_
- **R705** — administrator changes another user's role successfully → vaadin.show_notification — displays success notification 'Role updated for [username]' with sanitized HTML  _provisional · code, git_
- **R713** — user selects a new role (ADMIN) in the change-role ComboBox → user.update — updates the user model's role field to the selected role  _provisional · code, git_
- **R861** — administrator interacts with user grid → user.update — allows administrators to edit user roles  _provisional · comment_
- **R864** — getUserId() is called → returns the userId field value  _provisional · code_

##### authorize_role

- **R635** — User entity role field is accessed → user.authorize_role — returns the user's assigned role (GUEST, USER, or ADMIN)  _provisional · code, comment_
- **R634** — user has ADMIN role and selects a product in the grid and clicks edit button → vaadin.bind_field — price field is populated with selected product's price value  _provisional · code, git_
- **R636** — username is null or equals GUEST_USER_ID → user.authorize_role — returns GUEST role for null or guest username  _provisional · code, git_
- **R639** — repository lookup returns null for username → user.authorize_role — returns GUEST role when repository cannot resolve the user  _provisional · code, git_
- **R641** — user role is null → user.authorize_role — defaults missing role to GUEST role  _provisional · code, git_
- **R643** — caller requests admin status check → delegates admin check to AppUI instance — retrieves UI, casts to AppUI, and invokes its isAdmin() method  _provisional · code, git_
- **R644** — role check fails (not ADMIN) → vaadin.navigate_view — calls buildView() to transition to access-denied state  _provisional · code, git_
- **R651** — test setup for edit dialog verification → user.authorize_role — simulates admin login via LoginChangeEvent  _provisional · code, git_
- **R824** — determining if a user is the current authenticated user → compares user's username against the current session username  _provisional · code_
- **R825** — user parameter is null → returns false when user is null (defensive null handling)  _provisional · code_
- **R826** — user's username is null → returns false when username is null (defensive null handling)  _provisional · code_
- **R827** — caller requests admin status check → vaadin.access_ui_thread — accesses UI instance to retrieve admin status (delegates to parent AppUI)  _provisional · code_
- **R828** — caller requests admin status check → user.authorize_role — delegates admin role check to AppUI (realises authorization requirement)  _provisional · code_
- **R829** — UI instance is not AppUI → user.authorize_role — returns false (not admin) when UI is not AppUI type  _provisional · code_
- **R830** — UI instance is AppUI → user.authorize_role — queries AppUI.isAdmin() to determine admin status  _provisional · code_
- **R831** — login change event received → spring_security.check_authority — checks if current user has admin authority  _provisional · code_
- **R624** — user has ADMIN role → user.authorize_role — grants access to edit category functionality based on ADMIN role  _provisional · code, git_
- **R626** — user role is ADMIN → user.authorize_role — edit button visibility is controlled by ADMIN role authorization  _provisional · code, git_
- **R627** — user has ADMIN role → user.authorize_role — verifies user has ADMIN role before allowing category edit  _provisional · code, git_
- **R628** — user has ADMIN role AND a product is selected in the grid → vaadin.render_grid — retrieves first item from products grid for selection  _provisional · code, git_
- **R629** — login event with admin role → user.authorize_role — verifies admin role and preserves admin UI state  _provisional · code, git_
- **R630** — user is logged in → user.authorize_role — Add Product button is visible only when user is logged in  _provisional · code, git_
- **R631** — admin role user logged in → user.authorize_role — enables admin edit button and text area access via LoginChangeEvent with Role.ADMIN  _provisional · code, git_
- **R632** — user has ADMIN role → user.authorize_role — checks user has ADMIN role before allowing edit operation  _provisional · code, git_
- **R633** — user is logged in with USER role → user.authorize_role — makes Add Product button visible after login event  _provisional · code, git_
- **R637** — authority string starts with ROLE_ and can be parsed as User.Role enum value → user.authorize_role — resolves role by converting authority string (after ROLE_ prefix) to User.Role enum  _provisional · code, git_
- **R640** — repository lookup succeeds → user.authorize_role — returns role from resolved user entity when repository lookup succeeds  _provisional · code, git_
- **R642** — grid selection changes → user.authorize_role — Edit Product button becomes visible only when a product is selected AND user is admin  _provisional · code, git_
- **R645** — AboutView is initialized → user.authorize_role — updates edit button visibility based on admin role check  _provisional · code, git_
- **R646** — test setup for AboutView with admin role → user.authorize_role — view responds to login change event with admin role  _provisional · code, git_
- **R650** — login event received with ADMIN role → user.authorize_role — verifies user role against ADMIN requirement (realises UI access control)  _provisional · code, git_
- **R652** — test setup for product editing → user.authorize_role — verifies user has ADMIN role via login change event  _provisional · code, git_
- **R654** — test setup for UserManagementView → user.authorize_role — configures view with admin privileges and authenticated state for logged-in user 'admin'  _provisional · code, git_
- **R820** — ProductView is attached to the UI and user is logged in → user.authorize_role — makes add product button visible when user is authenticated  _provisional · code_
- **R821** — ProductView needs to determine admin status → vaadin.delegate_to_ui — delegates admin check to parent AppUI instance  _provisional · code_
- **R817** — User entity has role field → user.authorize_role — User entity supports role-based authorization (users have different roles: GUEST, USER, ADMIN)  _provisional · comment_
- **R625** — user has ADMIN role → user.authorize_role — admin role is verified before edit operation is permitted  _provisional · code, git_

## framework

### Behaviour

#### broadcasting

- **R1839** — listener is null → null listener parameter is accepted and ignored (no-op registration)  _provisional · code_

### Implementation

#### broadcasting

- **R1774** — cache snapshots are updated → broadcaster.notify_listeners — broadcasts change event for PRODUCT, CATEGORY, and USER entity types via AppDataBroadcaster  _provisional · code, git_
- **R1775** — login state refresh completes → broadcaster.notify_listeners — fires login change event to notify subscribers  _provisional · code, git_
- **R1776** — data change notification is broadcast → broadcaster.notify_listeners — iterates all registered listeners and invokes their onDataChanged callback  _provisional · code, comment, git_
- **R1777** — listener has registered entity types AND none match the changed types → broadcaster.notify_listeners — skips notification when listener's registered types do not intersect with changed types  _provisional · code, git_
- **R1778** — listener has no registered entity types → broadcaster.notify_listeners — notifies listener (empty registered types means interested in all changes)  _provisional · code, git_
- **R1779** — listener callback is invoked → broadcaster.notify_listeners — wraps listener.onDataChanged() in try-catch to isolate listener exceptions  _provisional · code, git_
- **R1780** — broadcast is invoked → broadcaster.notify_listeners — logs listener count and changed entity types at info level  _provisional · code, git_
- **R1781** — listener registration → listener is registered only for Category entity type changes (no need to check changedTypes parameter)  _provisional · code, git_
- **R1837** — broadcasts and registration/unregistration operations occur → thread-safe concurrent access — listener list is CopyOnWriteArrayList enabling concurrent broadcasts and (un)registrations  _provisional · comment_
- **R1783** — view attached to UI → broadcaster.register_listener — registers broadcastListener with AppDataBroadcaster to receive push events  _provisional · code, git_
- **R1784** — Category entity data changes → broadcaster.register_listener — subscribes CategoryView to Category entity change notifications  _provisional · code, git_
- **R1841** — listener is non-null → logs debug event with current listener count after registration  _provisional · code_
- **R1843** — ProductView is attached to the UI → broadcaster.register_listener — subscribes view to application-wide broadcast events for real-time updates  _provisional · code_
- **R1842** — view component lifecycle → broadcaster.register_listener — views must register on attach and unregister on detach to avoid memory leaks  _provisional · comment_
- **R1782** — CategoryView detaches from UI → broadcaster.register_listener — unregisters broadcast listener on detach to prevent memory leaks and stale updates  _provisional · code, git_
- **R1840** — listener is non-null → prevents duplicate registration — listener is added only if absent from the collection  _provisional · code_
- **R1838** — application data changes and listeners are registered → broadcaster.register_listener — components subscribe to push events via DataChangeListener callback  _provisional · comment_
- **R1768** — listener unregistration requested → broadcaster.unregister_listener — removes listener from subscriber list  _corroborated · code, comment, git_
- **R1785** — listener unregistration completes → logs listener count after unregistration (debug-level structured log with key app_broadcaster_unregister)  _provisional · code, git_

#### dataset

- **R1788** — caller requests the active DataSet → returns the activeDataSet field value  _provisional · code, git_
- **R1844** — mock dataset initialization → product.list — operates on a mock dataset containing three products: Book A (12.99 €, AVAILABLE, stock 5, Books), Gadget B (99.00 €, COMING, stock 0, Electronics), Book C (7.50 €, DISCONTINUED, stock 2, Books + Electronics)  _provisional · comment_

#### events

- **R1787** — category or product data changes → delegates to onCategoryOrProductDataChanged() without filtering on changed entity types  _provisional · code, git_
- **R1786** — category or product data changes → broadcaster.register_listener — receives data change notifications for category and product entity types  _provisional · code, git_
- **R1769** — data change event received for any EntityType → broadcaster.register_listener — subscribes to AppDataBroadcaster push events and delegates to onMessageDataChanged  _corroborated · code, comment, git_
- **R1789** — login change event fires with admin role → session.establish — establishes admin session in ProductView  _provisional · code, git_
- **R1821** — LoginChangeEvent string representation requested → produces string containing loggedIn flag, username, and role fields  _provisional · code, git_

#### spring_boot

- **R1792** — UserManagementView is instantiated → spring_boot.inject_dependency — receives AppDataCache via constructor injection  _provisional · code, git_
- **R1793** — UserManagementView is instantiated → stores AppDataCache reference for later use by view operations  _provisional · code, git_
- **R1794** — UserManagementView is instantiated → retrieves UserService from AppDataCache for user management operations  _provisional · code, git_
- **R1795** — UserServiceImpl is instantiated → spring_boot.inject_dependency — wires UserRepository into the service via constructor injection  _provisional · code, comment, git_
- **R1796** — UserServiceImpl is instantiated → spring_boot.inject_dependency — wires PasswordEncoder into the service via constructor injection  _provisional · code, git_
- **R1797** — test setUp executes → spring_boot.inject_dependency — mocks ProductDataService, UserService, and AppDataCache dependencies  _provisional · code, git_
- **R1798** — test setup for ProductViewFilterTest → spring_boot.inject_dependency — mocks UserService and wires into AppDataCache  _provisional · code, git_
- **R1799** — test setUp for ProductView UI test → spring_boot.inject_dependency — mocks ProductDataService and configures AppDataCache to return it  _provisional · code, git_
- **R1800** — test setUp for ProductView UI test → spring_boot.inject_dependency — mocks UserService and configures AppDataCache to return it  _provisional · code, git_
- **R1801** — DemoDataInitializer is instantiated → spring_boot.inject_dependency — wires ProductRepository, CategoryRepository, UserRepository, MessageRepository, and PasswordEncoder into DemoDataInitializer via constructor injection  _provisional · code, git_
- **R1802** — application startup → spring_boot.inject_dependency — wires ProductDataService, UserService, and MessageService into AppDataCache via constructor injection  _provisional · code, git_
- **R1803** — MessageServiceImpl is instantiated → spring_boot.inject_dependency — MessageRepository is injected into MessageServiceImpl via constructor  _provisional · code, git_
- **R1804** — ProductDataServiceImpl instance is created → spring_boot.inject_dependency — wires ProductRepository, CategoryRepository, DraftRepository, and UserRepository into ProductDataServiceImpl  _provisional · code, git_
- **R1805** — UserServiceImpl is instantiated → spring_boot.inject_dependency — injects backend.mode configuration property (defaults to empty string if absent)  _provisional · code, git_
- **R1806** — SecurityConfig constructor executes → logs 'security_config_loaded' event for structured event logging  _provisional · code, git_
- **R1808** — MainView constructor is called with AppDataCache → spring_boot.inject_dependency — receives AppDataCache via constructor injection  _provisional · code, git_
- **R1809** — MainView constructor completes → stores AppDataCache reference for later use  _provisional · code, git_
- **R1810** — MainView constructor completes → retrieves and stores UserService from AppDataCache  _provisional · code, git_
- **R1812** — ProductDataService dependency injection → spring_boot.inject_dependency — ProductDataService is wired into the test context  _provisional · code, git_
- **R1813** — UserService dependency injection → spring_boot.inject_dependency — UserService is wired into the test context  _provisional · code, git_
- **R1814** — AppDataCache dependency injection → spring_boot.inject_dependency — AppDataCache is wired into the test context  _provisional · code, git_
- **R1815** — test setup for ProductDataService unit tests → spring_boot.inject_dependency — mocks productRepository, categoryRepository, draftRepository, userRepository and injects them into ProductDataServiceImpl  _provisional · code, git_
- **R1816** — test setup for UserService unit tests → spring_boot.inject_dependency — constructs UserServiceImpl with repository, encoder, and empty string parameter  _provisional · code, git_
- **R1817** — test setup for AboutView UI tests → spring_boot.inject_dependency — mocks MessageService dependency for testing  _provisional · code, git_
- **R1818** — test setup for AboutView UI tests → spring_boot.inject_dependency — configures AppDataCache to return mocked MessageService  _provisional · code, git_
- **R1819** — test setup for CategoryView UI tests → spring_boot.inject_dependency — configures AppDataCache mock to return ProductDataService and empty categories list  _provisional · code, git_
- **R1820** — test setup for UserManagementView → spring_boot.inject_dependency — mocks AppDataCache and UserService and wires them together  _provisional · code, git_
- **R1845** — ProductView constructor is invoked → spring_boot.inject_dependency — extracts UserService from AppDataCache and stores reference  _provisional · code_
- **R1846** — ProductView constructor is invoked → spring_boot.inject_dependency — extracts ProductDataService from AppDataCache and stores reference  _provisional · code_
- **R1847** — caller requests MessageService instance → spring_boot.inject_dependency — returns injected MessageService dependency  _provisional · code_
- **R1848** — caller requests UserService → spring_boot.inject_dependency — returns the injected UserService instance  _provisional · code_
- **R1849** — MainView needs AboutView instance → spring_boot.inject_dependency — receives appDataCache via dependency injection for AboutView construction  _provisional · code_
- **R1850** — ProductView constructor is invoked → spring_boot.inject_dependency — retrieves AppDataCache dependency via constructor injection  _provisional · code_
- **R1807** — AppUI constructor is invoked with MainView parameter → spring_boot.inject_dependency — wires MainView bean into AppUI via constructor injection  _provisional · code, git_
- **R1811** — ProductView requires data access → spring_boot.inject_dependency — provides appDataCache to ProductView for data retrieval  _provisional · code, git_

##### autoconfigure_bean

- **R1770** — application startup → spring_boot.autoconfigure_bean — init() is invoked automatically at application startup via @PostConstruct  _corroborated · code, comment, git_
- **R1771** — application startup → eagerly loads products and categories from database at startup by calling refreshAll()  _corroborated · code, comment, git_
- **R1772** — application startup → spring_boot.autoconfigure_bean — registers UserIdMdcFilter as a Spring-managed bean  _corroborated · code, comment, git_
- **R1773** — Spring Boot application context startup → spring_boot.autoconfigure_bean — Spring Boot auto-configures and wires all application beans  _provisional · code, comment, git_
- **R1791** — Spring Security configuration is initialised → spring_boot.autoconfigure_bean — registers BCryptPasswordEncoder as the PasswordEncoder bean  _provisional · code, git_
- **R1790** — ProductDataServiceImpl bean is created → logs bean creation event with message 'bean_created: ProductDataServiceImpl'  _provisional · code, git_

#### validation

- **R1822** — AboutView has an existing admin message → validator.check_constraint — verifies timestamp caption is not null  _provisional · code, git_
- **R1823** — AboutView has an existing admin message → validator.check_constraint — verifies timestamp caption is not empty string  _provisional · code, git_
- **R1825** — draftProduct.productName is null or length < 2 → validator.check_constraint — validates productName minimum length and applies default [value 200 filled from code]  _provisional · code, git_
- **R1826** — draftProduct.productName length > 200 → validator.check_constraint — validates productName maximum length and truncates  _provisional · code, git_
- **R1829** — principal string representation exceeds 64 characters → validator.check_constraint — truncates user identifier to 64 characters and logs a warning  _provisional · code, git_
- **R1830** — user types in username field → validator.check_constraint — validates username on every value change (live validation)  _provisional · code, git_
- **R1832** — username input contains leading or trailing whitespace → validator.check_constraint — trims whitespace from username before validation  _provisional · code, git_
- **R1833** — test execution for AboutView → validator.check_constraint — test verifies TextArea max length matches configured constant  _provisional · code, git_
- **R1834** — test verifies ProductView button presence → validator.check_constraint — test asserts that the 'Switch data set' button exists in the UI  _provisional · code, git_
- **R1824** — username already exists in the collection being built → validator.check_constraint — prevents duplicate usernames within the generated user list (skips creation if username already present)  _provisional · code, git_
- **R1827** — user parameter provided → validator.check_constraint — rejects null user with IllegalArgumentException  _provisional · code, git_
- **R1828** — user parameter provided → validator.check_constraint — rejects null username with IllegalArgumentException  _provisional · code, git_
- **R1831** — username fails re-validation on save → validator.check_constraint — performs server-side validation guard before database persistence  _provisional · code, git_
- **R1835** — test suite execution → validator.check_constraint — test verifies UserManagementView implements LoginChangeListener (validates broadcast listener registration contract)  _provisional · code, git_
- **R1851** — test execution for ProductDataService → validator.check_constraint — verifies that repository.findById is called exactly once with the expected ID  _provisional · code_
- **R1836** — userService.updateUser throws IllegalArgumentException → validator.collect_errors — catches exception, logs warning, updates validation label with failure message  _provisional · code, git_

## persistence

### Behaviour

#### cache

- **R1577** — exception occurs during category refresh → catches all exceptions and logs error (app_data_category_cache_refresh_failed) without propagating failure  _provisional · code, git_
- **R1578** — exception occurs during cache refresh → logs error and continues execution — refresh failure does not crash the application  _provisional · code, git_
- **R1579** — any exception occurs during user refresh → catches all exceptions and logs error — prevents refresh failure from propagating  _provisional · code, git_

#### jpa

- **R1732** — category delete in ProductDataService → jpa.delete_entity — category delete performs cascading delete (removes dependent entities)  _provisional · comment_
- **R1733** — draft cleanup in ProductDataService → jpa.delete_entity — draft lifecycle includes duplicate cleanup (removes duplicate draft entries)  _provisional · comment_
- **R1600** — findCategoriesByIds called with a set containing both existing and non-existing category IDs → category.find_by_ids_filters_missing — filters out missing categories, returning only those that exist in the repository  _provisional · code, git_
- **R1608** — getProductById called with null id → validation.reject_input — rejects null product id (throws NullPointerException)  _provisional · code, git_
- **R1611** — category exists and is referenced by products → product.delete_category — removes category from all products that reference it before deleting the category  _provisional · code, git_
- **R1623** — Category copy constructor receives null argument → validation.reject_input — rejects null category argument with NullPointerException (prevents crash from null dereference)  _provisional · code, git_
- **R1678** — repository query returns null → rejects null result with IllegalStateException — repository returning null should not happen but is guarded  _provisional · code, git_
- **R1673** — exception occurs during product refresh → catches all exceptions and logs error (app_data_product_cache_refresh_failed) — prevents refresh failure from propagating  _provisional · code, git_
- **R1694** — findCategoriesByIds called with null argument → validation.reject_input — rejects null set argument with NullPointerException  _provisional · code, git_
- **R1757** — username parameter is null → validation.reject_input — rejects null username with NullPointerException (requires non-null contract)  _provisional · git_

### Implementation

#### cache

- **R1714** — cache snapshot access → cache.atomic_read — readers see consistent immutable snapshots via AtomicReference even during refresh  _provisional · comment_
- **R1555** — application startup → cache.check_loaded — checks whether cache snapshots (products, categories, users) are all populated and non-empty  _provisional · code, comment, git_
- **R1715** — application startup → cache.eager_load — products and categories are eagerly loaded from database at startup  _provisional · comment_
- **R1716** — application startup → cache.eager_load — eagerly loads products and categories from the database at startup and keeps read-only snapshots in memory  _provisional · comment_
- **R1717** — application startup → eagerly loads products from database at startup and keeps read-only snapshot in memory  _provisional · comment_
- **R1718** — application startup → cache.initialize_singleton — creates application-scoped singleton that eagerly loads products and categories from database at startup  _provisional · comment_
- **R1556** — user snapshot has been created → stores snapshot in AtomicReference — ensures thread-safe publication of consistent snapshot  _provisional · code, comment, git_
- **R1719** — concurrent read during refresh → cache.thread_safe_read — achieves thread-safety via AtomicReference so readers always see a consistent, immutable snapshot even while a refresh is in progress  _provisional · comment_
- **R1720** — concurrent reads occur during refresh → readers always see a consistent, immutable snapshot even while refresh is in progress (thread-safety via AtomicReference)  _provisional · comment_
- **R1721** — cache refresh is requested → thread-safe snapshot swap via AtomicReference — readers see consistent immutable snapshot even during refresh  _provisional · comment_
- **R1722** — cache refresh operation → cache.swap_snapshots_atomically — swaps product and category snapshots together in refreshAll() so consumers always see a consistent pair (no stale categories while products reference updated ones)  _provisional · comment_
- **R1723** — categories and products are cached together → cache.atomic_swap_pair — both snapshots are swapped together in refreshAll() so that consumers always see a consistent pair (no stale categories while products already reference updated ones)  _provisional · comment_
- **R1724** — cache refresh operation → swaps products and categories together in refreshAll() so consumers always see consistent pair — no stale categories while products reference updated ones  _provisional · comment_
- **R1725** — refreshAll is invoked → swaps product and category snapshots together so consumers always see a consistent pair (no stale categories while products reference updated ones)  _provisional · comment_
- **R1552** — cache refresh completes successfully → broadcaster.notify_listeners — broadcasts change notification for PRODUCT, CATEGORY, and USER entity types via AppDataBroadcaster  _corroborated · code, git_
- **R1573** — cache is refreshed successfully → logs cache refresh event with category count (app_data_category_cache_refreshed)  _provisional · code, git_
- **R1574** — cache refresh completes successfully → logs cache refresh event with entity counts (productCount, categoryCount, userCount)  _provisional · code, git_
- **R1575** — user cache has been refreshed → logs successful refresh with user count — emits app_data_user_cache_refreshed event  _provisional · code, git_
- **R1557** — cache refresh is requested → updates cachedProducts, cachedCategories, and cachedUsers atomically — all three snapshots are swapped together so consumers always see a consistent set  _corroborated · code, comment, git_
- **R1576** — cache refresh is requested → jpa.query_repository — fetches all products, categories, and users from database via productDataService.getAllDataForCache()  _provisional · code, git_
- **R1580** — users have been loaded from database → creates immutable snapshot of loaded users — wraps collection in unmodifiable list  _provisional · code, git_
- **R1726** — cache refresh operation → cache.swap_together — products and categories snapshots are swapped atomically in refreshAll() so consumers always see a consistent pair (no stale categories while products reference updated ones)  _provisional · comment_
- **R1558** — category snapshot is created → atomically updates cachedCategories reference (thread-safe via AtomicReference.set)  _corroborated · code, comment, git_
- **R1581** — caller requests product data service reference → provides access to the singleton ProductDataService instance holding read-only product snapshots  _provisional · code, comment_
- **R1727** — refreshAll() executes → swaps both product and category snapshots together atomically so consumers always see a consistent pair  _provisional · comment_
- **R1705** — cache snapshots are updated → logs successful refresh with product count and category count at INFO level  _provisional · code, git_
- **R1706** — categories are loaded → creates immutable snapshot of loaded categories (unmodifiable list wrapping a defensive copy)  _provisional · code, git_
- **R1572** — product and category lists are extracted → updates cachedProducts and cachedCategories atomically via AtomicReference.set() to ensure thread-safe snapshot swap  _corroborated · code, comment, git_

#### demo_data

- **R1553** — database is empty (product count = 0 and category count = 0) → transaction.commit_changes — executes data insertion within transactional boundary  _corroborated · code, comment, git_
- **R1582** — database is empty and categories are being initialized → validation.sanitize_html — sanitizes category names for user-facing HTML output  _provisional · code, git_
- **R1583** — database is empty and products are being initialized → validation.sanitize_html — sanitizes product names for user-facing HTML output  _provisional · code, git_
- **R1584** — database is empty and message is being initialized → validation.sanitize_html — sanitizes message content for user-facing HTML output  _provisional · code, git_
- **R1728** — database is empty at application startup → h2.initialize_schema — initializes demo data in the database (populates products, categories, users, messages)  _provisional · comment_
- **R1729** — application context startup → h2.initialize_schema — @PostConstruct demo data initialization completes during context startup  _provisional · comment_
- **R1730** — test fixture initialization → h2.initialize_schema — MOCK data set contains three products with defined categories (Book A {Books}, Gadget B {Electronics}, Book C {Books, Electronics})  _provisional · comment_

#### jpa

- **R1585** — comparing AbstractEntity with object of different class → jpa.reject_class_mismatch — returns false when compared object has different runtime class  _provisional · code, git_
- **R1586** — entity has non-null id → jpa.compute_entity_hash — computes hash code based on entity id when id is present  _provisional · code, git_
- **R1587** — entity has null id → jpa.compute_entity_hash — delegates to Object.hashCode() when id is null (pre-persistence state)  _provisional · code, git_
- **R1588** — draftProduct is null → jpa.delete_entity — removes all user's drafts via draftRepository.deleteAll  _provisional · code, git_
- **R1589** — user entity found for deletion → jpa.delete_entity — removes user entity from database  _provisional · code, git_
- **R1590** — deleteCategory called with null ID argument → jpa.delete_entity — does NOT invoke repository delete when null ID is rejected  _provisional · code, git_
- **R1591** — product with given ID exists in repository → jpa.delete_entity — remove entity from database (deletes the found product)  _provisional · code, git_
- **R1592** — category to be deleted has no products or drafts referencing it → jpa.delete_entity — removes category from database  _provisional · code, git_
- **R1593** — deleteProduct called with null id → jpa.delete_entity — does not invoke repository delete when id is null  _provisional · code, git_
- **R1731** — draft deletion fails → jpa.persist_entity — log error with user ID when draft deletion throws exception  _provisional · code_
- **R1594** — user clicks Save button in add product dialog → jpa.find_by_criteria — resolves selected category IDs to category entities via productDataService.findCategoriesByIds before save  _provisional · code, git_
- **R1559** — entity has a primary key → jpa.find_by_id — provides access to the entity's primary key identifier  _provisional · code, comment, git_
- **R1596** — product retrieval by ID when product exists in repository → returns product with its productName field populated  _provisional · code, git_
- **R1597** — product retrieval by ID when product exists in repository → verifies repository interaction occurred exactly once with the requested ID  _provisional · code, git_
- **R1602** — deleteProduct called with id that does not exist in database → jpa.find_by_id — queries repository by id and returns null when product not found  _provisional · code, git_
- **R1603** — deleteCategory called with a category ID that does not exist → jpa.find_by_id — queries category by ID and returns empty Optional when not found  _provisional · code, git_
- **R1604** — user.delete operation invoked → jpa.find_by_id — retrieves user entity by primary key before deletion  _provisional · code, git_
- **R1605** — product with given ID exists in repository → jpa.find_by_id — retrieve entity by primary key (finds product before deletion)  _provisional · code, git_
- **R1606** — category to be deleted has no products or drafts referencing it → jpa.find_by_id — retrieves category by ID to verify existence  _provisional · code, git_
- **R1607** — findCategoriesByIds called with empty set → jpa.find_by_id — does not query individual category records when input is empty  _provisional · code, git_
- **R1609** — updateCategory called with a different instance of an existing category (same ID, different name) → jpa.find_by_id — retrieves existing category entity by ID from repository  _provisional · code, git_
- **R1734** — Product entity availability property is accessed → jpa.find_by_id — retrieves the availability field value from the Product entity  _provisional · code_
- **R1735** — Product entity field access → jpa.find_by_id — retrieves stockCount field value from Product entity  _provisional · code_
- **R1736** — Draft entity queried for its associated product identifier → jpa.find_by_id — retrieves the productId field value from the Draft entity  _provisional · code_
- **R1737** — message has an id (messageId != null) → jpa.find_by_id — retrieves existing message by id  _provisional · code_
- **R1738** — method is invoked with a set of IDs → logs the count of category IDs being fetched with key 'categories_fetch_by_ids'  _provisional · code_
- **R1739** — product ID is null → returns null when product ID is null  _provisional · code_
- **R1740** — product ID matches an existing product in the current grid → jpa.find_by_id — iterates current products and returns the product whose ID equals the given product ID  _provisional · code_
- **R1741** — product ID does not match any product in the current grid → returns null when no product with the given ID is found  _provisional · code_
- **R1742** — product ID does not exist in repository → jpa.find_by_id — retrieves product by ID from repository, returning empty Optional when not found  _provisional · code_
- **R1595** — product retrieval by ID when product exists in repository → jpa.find_by_id — retrieves product entity from repository by primary key  _provisional · code, git_
- **R1598** — product retrieval by ID when product exists in repository → returns non-null product instance  _provisional · code, git_
- **R1599** — findCategoriesByIds called with a set containing both existing and non-existing category IDs → jpa.find_by_id — retrieves categories by ID from repository, once per ID in the input set  _provisional · code, git_
- **R1601** — deleteProduct called with null id → jpa.find_by_id — validates id is non-null via Objects.requireNonNull before repository access  _provisional · code, git_
- **R1610** — deleteCategory called with a category ID that exists and is referenced by products → jpa.merge_entity — removes category from each product's category collection and saves updated product  _provisional · code, git_
- **R1612** — user does not exist in repository → jpa.persist_entity — saves new user entity to database  _provisional · code, git_
- **R1613** — updateCategory called with a different instance of an existing category (same ID, different name) → jpa.merge_entity — updates name field on the existing entity instance retrieved by ID, not on the passed-in instance  _provisional · code, git_
- **R1615** — trimmed text is ready to persist → jpa.merge_entity — message service updates message with trimmed content  _provisional · code, git_
- **R1616** — user clicks save button after editing category → jpa.merge_entity — category entity is updated via productDataService.updateCategory  _provisional · code, git_
- **R1743** — message has an id and exists in database → jpa.merge_entity — updates existing message content and timestamp  _provisional · code_
- **R1614** — updating a category when duplicate name is detected → jpa.merge_entity — prevents save operation when duplicate name is found (save never called)  _provisional · code, git_
- **R1561** — Draft entity instantiation → jpa.persist_entity — Draft is a JPA entity that can be persisted to database  _corroborated · code, comment, git_
- **R1562** — Message entity dateStamp field is assigned → jpa.persist_entity — stores dateStamp value in Message entity (setter enables persistence of timestamp)  _corroborated · code, comment, git_
- **R1563** — Draft entity is associated with a User → jpa.persist_entity — Draft stores reference to User via setUser  _corroborated · code, comment, git_
- **R1565** — Product entity has availability status → jpa.persist_entity — Product entity stores availability field via JPA  _corroborated · code, comment, git_
- **R1634** — User entity field access → jpa.persist_entity — User entity persists passwd field to database  _corroborated · code, comment_
- **R1560** — entity has version field → jpa.persist_entity — provides version field for optimistic locking (part of JPA entity persistence infrastructure)  _provisional · code, comment, git_
- **R1564** — Product entity is instantiated → jpa.persist_entity — provides no-argument constructor required by JPA for entity instantiation  _provisional · code, comment, git_
- **R1566** — Product entity has categories field → jpa.persist_entity — Product can be associated with multiple Category entities via a categories collection  _provisional · code, comment, git_
- **R1567** — User entity instantiation → jpa.persist_entity — provides no-argument constructor required by JPA for entity instantiation  _provisional · code, comment, git_
- **R1617** — entity has version field → jpa.persist_entity — setter allows updating the version field value for optimistic locking  _provisional · code, comment_
- **R1618** — Draft entity has categories property → jpa.persist_entity — categories field is persisted as part of Draft entity state  _provisional · code, git_
- **R1620** — Category copy constructor is invoked → jpa.persist_entity — creates new Category instance by copying all fields from source category (id, name, version)  _provisional · code, git_
- **R1621** — entity ID assignment → jpa.persist_entity — assigns Long ID to entity instance  _provisional · code, git_
- **R1622** — Availability enum constant is constructed → jpa.persist_entity — constructor stores the name field for enum constant persistence  _provisional · code, git_
- **R1625** — Draft availability field is updated → jpa.persist_entity — persists the availability value to the Draft entity (stores the mutated field state)  _provisional · code, git_
- **R1626** — Draft entity has productId field → jpa.persist_entity — Draft stores productId as a Long field  _provisional · code, git_
- **R1628** — Message entity is instantiated with message content and date stamp → jpa.persist_entity — initializes Message entity by setting message content and date stamp fields via setters  _provisional · code, git_
- **R1629** — creating a Category entity with a given name → jpa.persist_entity — instantiates Category entity, sets name property, and returns the configured object  _provisional · code, git_
- **R1630** — creating mock user data for demo/testing → jpa.persist_entity — creates one guest user with username 'Guest', password 'guest', and role GUEST  _provisional · code, git_
- **R1631** — creating mock user data for demo/testing → jpa.persist_entity — creates ten regular users with usernames 'User0' through 'User9', passwords 'user0' through 'user9', and role USER  _provisional · code, git_
- **R1632** — creating mock user data for demo/testing → jpa.persist_entity — creates two admin users with usernames 'Admin' and 'Super', passwords 'admin' and 'super', and role ADMIN  _provisional · code, git_
- **R1633** — User entity is instantiated with id, username, passwd, and role → jpa.persist_entity — initializes User entity fields via setter methods  _provisional · code, git_
- **R1636** — database is empty (userCount == 0) → jpa.persist_entity — creates demo users by persisting User entities via repository.saveAll  _provisional · code, git_
- **R1638** — draftProduct is non-null after validation → jpa.persist_entity — creates Draft entity from Product and User, saves via draftRepository  _provisional · code, git_
- **R1639** — category ID is not null and category exists → jpa.persist_entity — explicitly saves updated category (redundant but easier to test than implicit save)  _provisional · code, git_
- **R1640** — category is being persisted → logs category_persisting event with category ID  _provisional · code, git_
- **R1642** — username already exists for a different user → jpa.query_repository — queries repository by username to detect collision  _provisional · code, git_
- **R1643** — user clicks save with valid username → jpa.persist_entity — persists new user entity with USER role to database  _provisional · code, git_
- **R1644** — current dataset is DATABASE and user is authenticated → jpa.persist_entity — saves draft product via productDataService  _provisional · code, git_
- **R1645** — test helper needs a Category instance with specified id and name → jpa.persist_entity — creates a Category entity and populates its id and name fields  _provisional · code, git_
- **R1646** — test setup for ProductDataService unit tests → jpa.persist_entity — configures all repository mocks to return the same entity instance passed to save() (echo behaviour for test isolation)  _provisional · code, git_
- **R1649** — sanitized input ready for persistence → jpa.persist_entity — calls messageService.updateMessage with sanitized text only  _provisional · code, git_
- **R1650** — product form is submitted with valid data → jpa.persist_entity — persists the product with resolved categories via productDataService.updateProduct  _provisional · code, git_
- **R1744** — Message entity field update → jpa.persist_entity — stores message content in entity field  _provisional · code_
- **R1748** — Draft entity stockCount field is updated → jpa.persist_entity — persists the stockCount value to the Draft entity in the database  _provisional · code_
- **R1750** — user password is updated → jpa.persist_entity — stores the new password value to the User entity field  _provisional · code_
- **R1751** — message has no id (messageId == null) → jpa.persist_entity — persists new message with current timestamp  _provisional · code_
- **R1619** — entity extends AbstractEntity base class → jpa.persist_entity — provides common ID field for all JPA entities  _provisional · comment, git_
- **R1752** — admin edits note → jpa.persist_entity — changes are persisted via MessageService  _provisional · comment_
- **R1624** — Category entity instantiation → jpa.persist_entity — provides no-argument constructor required by JPA for entity instantiation  _provisional · code, git_
- **R1627** — Message entity is instantiated → jpa.persist_entity — provides no-argument constructor required by JPA for entity instantiation  _provisional · code, git_
- **R1635** — database is empty (product count = 0 and category count = 0) → jpa.persist_entity — persists demo categories, products, and message entities to database  _provisional · code, git_
- **R1637** — user is null → jpa.persist_entity — validates user parameter with Objects.requireNonNull  _provisional · code, git_
- **R1641** — existing product updated → jpa.persist_entity — saves merged product via repository  _provisional · code, git_
- **R1647** — updateCategory called with a different instance of an existing category (same ID, different name) → jpa.persist_entity — saves the updated existing entity instance to repository  _provisional · code, git_
- **R1648** — updateCategory called with a new category (id=null) whose name duplicates an existing category → jpa.persist_entity — does NOT call save() when duplicate is detected (validation prevents persistence)  _provisional · code, git_
- **R1747** — category name is updated → jpa.persist_entity — assigns new name value to category entity field  _provisional · code_
- **R1745** — entity extends AbstractEntity base class → jpa.persist_entity — provides version field for optimistic locking  _provisional · comment_
- **R1746** — product categorization → jpa.persist_entity — category entity supports association with multiple products for logical grouping  _provisional · comment_
- **R1749** — Message entity persistence model → jpa.persist_entity — Message entity stores application status message content with a date stamp for display in About view  _provisional · comment_
- **R1554** — test setUp for ProductView UI test → jpa.query_repository — stubs ProductDataService.getAllProducts() to return test product collection  _corroborated · code, git_
- **R1568** — Category entity field access → jpa.query_repository — exposes category name via getter for retrieval operations  _corroborated · code, comment, git_
- **R1569** — Product entity queried for its categories → jpa.query_repository — returns the set of categories associated with the product  _corroborated · code, comment, git_
- **R1666** — User entity field retrieval → jpa.query_repository — User entity exposes passwd field for retrieval (getter returns stored password)  _corroborated · code, comment_
- **R1667** — User entity field access → jpa.query_repository — exposes username field via getter for JPA/authentication queries  _corroborated · code, comment_
- **R1570** — product snapshot created → updates cached product reference atomically (cachedProducts.set) — readers see consistent snapshot  _provisional · code, comment, git_
- **R1651** — cache refresh is triggered → jpa.query_repository — retrieves all products and categories from database via productDataService  _provisional · code, git_
- **R1652** — cache refresh is requested → jpa.query_repository — fetches all Product entities from productRepository  _provisional · code, git_
- **R1653** — cache refresh is requested → jpa.query_repository — fetches all Category entities from categoryRepository  _provisional · code, git_
- **R1654** — cache refresh is requested → jpa.query_repository — fetches all User entities from userRepository  _provisional · code, git_
- **R1655** — cache refresh is requested → returns map keyed by entity class (Product.class, Category.class, User.class) with corresponding entity lists as values  _provisional · code, git_
- **R1657** — product cache successfully refreshed → broadcaster.notify_listeners — broadcasts product entity change via AppDataBroadcaster.broadcast(EntityType.PRODUCT)  _provisional · code, git_
- **R1658** — caller requests all categories and products → jpa.query_repository — fetches all Product entities via productRepository.findAll()  _provisional · code, git_
- **R1659** — caller requests all categories and products → jpa.query_repository — fetches all Category entities via categoryRepository.findAll()  _provisional · code, git_
- **R1660** — findByUsername is called → transaction.begin_scope — executes within read-only transactional boundary (@Transactional(readOnly=true))  _provisional · code, git_
- **R1662** — category to be deleted has no products or drafts referencing it → jpa.query_repository — queries all products to check for references  _provisional · code, git_
- **R1663** — category to be deleted has no products or drafts referencing it → jpa.query_repository — queries all drafts to check for references  _provisional · code, git_
- **R1670** — refreshCategories is invoked → jpa.query_repository — retrieves all categories from database via productDataService.getAllCategories()  _provisional · code, git_
- **R1671** — product data needs to be refreshed → jpa.query_repository — retrieves all products from database via productDataService.getAllProducts()  _provisional · code, git_
- **R1674** — refreshUsers() is called → jpa.query_repository — retrieves all users from the database via userService  _provisional · code, git_
- **R1675** — getLastMessage is invoked → jpa.query_repository — executes repository query method findFirstByOrderByDateStampDesc to retrieve most recent message  _provisional · code, git_
- **R1677** — retrieving messages → jpa.query_repository — executes findAll query via messageRepository  _provisional · code, git_
- **R1679** — deleteCategory called with a category ID that exists and is referenced by products → jpa.query_repository — retrieves all products to check category references  _provisional · code, git_
- **R1680** — category exists and is referenced by drafts → jpa.query_repository — retrieves all drafts and filters those containing the category  _provisional · code, git_
- **R1681** — getAllProducts is invoked → jpa.query_repository — retrieves all products via productRepository.findAll()  _provisional · code, git_
- **R1682** — findByUsername is called with a username → jpa.query_repository — delegates to userRepository.findByUsername to retrieve user entity  _provisional · code, git_
- **R1684** — checking for duplicate username → jpa.query_repository — queries existing user by trimmed username via resolveExistingUser  _provisional · code, git_
- **R1685** — selected categories parameter is null or empty → returns empty set when input is null or empty  _provisional · code, git_
- **R1687** — all selected categories have null IDs → returns empty set when all category IDs are null (ID set becomes empty after filtering)  _provisional · code, git_
- **R1689** — DataSet.DATABASE equals currentDataSet → jpa.query_repository — retrieves categories from appDataCache (database-backed cache)  _provisional · code, git_
- **R1690** — broadcast event received AND current dataset is DATABASE → jpa.query_repository — retrieves current category collection from database via appDataCache.getCategories()  _provisional · code, git_
- **R1691** — message exists in service → jpa.query_repository — retrieves latest message via MessageService.getLastMessage()  _provisional · code, git_
- **R1692** — broadcast event received and UI instance is available → jpa.query_repository — retrieves latest message via messageService.getLastMessage()  _provisional · code, git_
- **R1693** — test setup for MainView UI unit tests → jpa.query_repository — stubs UserService.getAllUsers to return a guest user for authentication tests  _provisional · code, git_
- **R1697** — draft.restore retrieves a draft → jpa.query_repository — executes repository query method (draftRepository.findByUser) to fetch draft  _provisional · code, git_
- **R1698** — retrieving all products when repository is empty → jpa.query_repository — queries product repository via findAll() and returns empty collection when no products exist  _provisional · code, git_
- **R1699** — updating a category when another category already has the same name → jpa.query_repository — queries all categories to detect duplicate name (calls categoryRepository.findAll())  _provisional · code, git_
- **R1701** — test setup for UserService unit tests → jpa.query_repository — mocks UserRepository for database interaction testing  _provisional · code, git_
- **R1702** — test setup for CategoryView unit tests → jpa.query_repository — stubs appDataCache.getCategories() to return empty list  _provisional · code, git_
- **R1704** — admin user logs in to DATABASE dataset AND no draft exists for that user → jpa.query_repository — queries for draft via productDataService.findDraft and receives null  _provisional · code, git_
- **R1753** — Message entity getter invoked → jpa.query_repository — returns the message field value (simple accessor for JPA entity)  _provisional · code_
- **R1756** — user lookup completes → returns Optional wrapper around user entity (or empty Optional if not found)  _provisional · code_
- **R1759** — username parameter is provided → jpa.query_repository — queries user repository by trimmed username to resolve existing user  _provisional · code_
- **R1760** — username parameter is null or empty string → jpa.query_repository — returns null when username is null or whitespace (does not query the repository)  _provisional · code_
- **R1764** — test setup → jpa.query_repository — retrieves Category entity by name ('Electronics')  _provisional · code_
- **R1763** — test data set is loaded → jpa.query_repository — retrieves products from MOCK data set containing three products (Book A, Gadget B, Book C)  _provisional · comment_
- **R1656** — product cache successfully refreshed → logs successful refresh with product count (app_data_product_cache_refreshed)  _provisional · code, git_
- **R1661** — findByUsername is called → introduces artificial latency via randomWait(1) — delays execution for demonstration/testing purposes  _provisional · code, git_
- **R1664** — test execution → jpa.query_repository — retrieves all users via userRepository.findAll()  _provisional · code, git_
- **R1665** — creating a collection of Category entities → jpa.query_repository — iterates categoryNames and delegates to createCategory for each, accumulating results in a list  _provisional · code, git_
- **R1668** — database is empty → jpa.persist_entity — saves generated message to database via repository  _provisional · code, git_
- **R1669** — database is not empty (userCount > 0) → jpa.query_repository — checks existing user count via userRepository.count and skips initialization when non-zero  _provisional · code, git_
- **R1672** — products loaded from database → creates immutable snapshot of product collection (unmodifiable list wrapping a new ArrayList)  _provisional · code, git_
- **R1676** — MessageServiceImpl is instantiated → jpa.query_repository — MessageServiceImpl holds a reference to MessageRepository for database operations  _provisional · code, git_
- **R1683** — findByUsername completes → logs user_find_by_username_result with userId (or null if user not found)  _provisional · code, git_
- **R1686** — selected categories contain entries with null IDs → filters out categories with null IDs when extracting ID set  _provisional · code, git_
- **R1688** — selected categories contain valid IDs → jpa.query_repository — queries productDataService to retrieve managed category entities by their IDs  _provisional · code, git_
- **R1695** — findCategoriesByIds called with null argument → jpa.query_repository — does NOT call categoryRepository.findById when null is rejected (no database query issued)  _provisional · code, git_
- **R1696** — findDraft is called → jpa.query_repository — verifies that draftRepository.findByUser is invoked with the correct user parameter  _provisional · code, git_
- **R1700** — updateCategory called with a new category (id=null) whose name duplicates an existing category → jpa.query_repository — retrieves all existing categories via findAll() to check for duplicates  _provisional · code, git_
- **R1703** — CategoryView switches to database data source → jpa.query_repository — retrieves categories from appDataCache (mocked database source)  _provisional · code, git_
- **R1755** — retrieving category by name → jpa.query_repository — loads all categories from repository  _provisional · code_
- **R1761** — username parameter is non-null and non-empty → jpa.query_repository — queries userService.findByUsername and returns the found user or null if absent  _provisional · code_
- **R1762** — test verification for draft.restore → jpa.query_repository — verifies that draftRepository.findByUser was invoked with the correct user parameter  _provisional · code_
- **R1754** — products and categories need coordinated refresh → swaps product and category snapshots together in refreshAll() — consumers always see consistent pair with no stale categories  _provisional · comment_
- **R1758** — UserServiceImpl provides user operations → jpa.query_repository — uses Spring Data JPA repository for persistence operations  _provisional · comment_

#### transaction

- **R1709** — cache refresh is requested → transaction.begin_scope — executes within read-only transaction with REPEATABLE_READ isolation  _provisional · code, git_
- **R1711** — caller requests all categories and products → transaction.begin_scope — executes within a read-only transaction with REPEATABLE_READ isolation  _provisional · code, git_
- **R1707** — getLastMessage is invoked → transaction.begin_scope — operation runs within a read-only transactional boundary  _provisional · code, git_
- **R1708** — message retrieval operation → transaction.begin_scope — operates within read-only transactional boundary  _provisional · code, git_
- **R1710** — getAllProducts is invoked → transaction.begin_scope — executes within a read-only transactional boundary (@Transactional(readOnly = true))  _provisional · code, git_
- **R1766** — retrieving category by name → transaction.begin_scope — executes within read-only transaction boundary  _provisional · code_
- **R1765** — method invoked → transaction.require_external_call — transactional method must be called from outside the class to trigger transaction proxy  _provisional · comment_
- **R1571** — database is empty (userCount == 0) → transaction.commit_changes — persists demo user data within transactional boundary (method annotated @Transactional)  _corroborated · code, comment, git_
- **R1712** — user.delete operation invoked → transaction.commit_changes — persists deletion within transactional boundary  _provisional · code, git_
- **R1713** — user exists in repository → jpa.merge_entity — updates existing user entity fields (username, password, role) and persists  _provisional · code, git_
- **R1767** — updateMessage is called → transaction.commit_changes — persists changes within transactional boundary  _provisional · code_

## project_management

### Behaviour

#### startup

- **R1866** — full application context startup → application context starts successfully without wiring or configuration failures — catches problems that slice tests cannot detect  _provisional · code, comment_

## security

### Behaviour

#### authentication

- **R175** — verifyPassword called with null rawPassword argument → validation.reject_input — rejects null raw password with NullPointerException  _provisional · code, comment, git_
- **R170** — raw password parameter is null → validation.reject_input — rejects null password with NullPointerException (requires non-null raw password)  _provisional · code, git_
- **R282** — username parameter is null → returns null when username is null (accepts null input)  _provisional · code_
- **R283** — username parameter is empty or whitespace-only after trimming → returns null when username is empty or whitespace-only (rejects empty username)  _provisional · code_
- **R284** — userService is null (not injected) → returns null when userService is unavailable (graceful degradation)  _provisional · code_
- **R286** — user with trimmed username exists in repository → returns the User entity when found by username  _provisional · code_
- **R287** — user with trimmed username does not exist in repository → returns null when no user is found by username  _provisional · code_

#### authorization

- **R2** — user has admin role and is logged in → navigation.restrict_view — admin-edit button is visible to authenticated admin user  _corroborated · code, git_
- **R3** — user logs in → navigation.restrict_view — shows add-product button only when user is logged in  _provisional · code, git_
- **R14** — user lacks admin role → navigation.restrict_view — denies access to user management view for non-admin users  _provisional · code, comment, git_
- **R72** — user views About page → navigation.restrict_view — only Admin or Super roles can edit the message (edit capability restricted by role)  _provisional · code, comment_
- **R64** — user logs out (session invalidated) → navigation.restrict_view — admin-edit button is hidden after logout  _provisional · code, git_
- **R75** — user is logged out (LoginChangeEvent with isLoggedIn=false, role=GUEST) → navigation.restrict_view — Add Category button is hidden when user is logged out  _provisional · code, git_
- **R76** — user has non-admin role (USER) and is authenticated → navigation.restrict_view — edit category button is hidden for non-admin users  _provisional · code, git_
- **R77** — user has ADMIN role AND category selection exists → navigation.restrict_view — edit category button is visible (UI element access controlled by role)  _provisional · code, git_
- **R79** — user is logged in with USER role (non-admin) and a product is selected in the grid → navigation.restrict_view — edit product button is hidden for non-admin users when product is selected  _provisional · code, git_
- **R80** — user logs out (role becomes GUEST) → navigation.restrict_view — edit product button is hidden after logout  _provisional · code, git_
- **R81** — user is guest (not logged in) and a product grid item is selected → navigation.restrict_view — edit-product button is hidden when user lacks ADMIN role even with item selected  _provisional · code, git_
- **R82** — user is not logged in (guest access) → navigation.restrict_view — access denied label is displayed to guest users  _provisional · code, git_
- **R71** — UserManagementView displays user grid → navigation.restrict_view — admin-only view shows access-denied message to non-admin users (defense-in-depth)  _provisional · comment_
- **R244** — user attempts to access UserManagementView → navigation.restrict_view — restricts view access to administrators only (admin-only view)  _provisional · comment_
- **R245** — user accesses UserManagementView → navigation.restrict_view — only admin users can access user management; non-admin users see access-denied message  _provisional · comment_
- **R65** — user is non-admin (lacks admin role) → navigation.restrict_view — user sees access denied message mentioning administrator (view access is blocked)  _provisional · code, comment, git_
- **R73** — user has ROLE_USER authority (regular user) → navigation.restrict_view — users button exists in navigation bar but is hidden (not visible to regular users)  _provisional · code, git_
- **R74** — user has Guest role → navigation.restrict_view — users button exists in navigation bar but is hidden (not visible to Guest)  _provisional · code, git_
- **R78** — user is not authenticated (guest user) → navigation.restrict_view — Add Product button exists in the DOM but is hidden (not visible)  _provisional · code, git_
- **R84** — user role changes from ADMIN to USER mid-session → navigation.restrict_view — prevents access to user management view when role becomes non-admin  _provisional · code, git_
- **R242** — administrator accesses UserManagementView → user.list — displays grid of all users to administrators  _provisional · comment_
- **R243** — user has admin role → navigation.restrict_view — admin can edit the note (message of the day)  _provisional · comment_
- **R247** — user accessing UserManagementView without admin role → navigation.restrict_view — non-admin users are shown access-denied message (defense-in-depth)  _provisional · comment_
- **R248** — view displays categories → navigation.restrict_view — supports toggling between mock data and database data for category display  _provisional · comment_
- **R249** — user viewing About view → navigation.restrict_view — admins can edit the note; all users can view it (role-based access control)  _provisional · comment_

#### http

- **R52** — authenticated principal name is exactly 64 characters → filter.intercept_request — userId in MDC is not truncated when principal name is exactly 64 characters  _provisional · code, git_
- **R240** — UserIdMdcFilter processes request that throws exception → session.store_attribute — MDC userId is always cleared after request processing, regardless of success or failure  _provisional · comment_
- **R13** — any HTTP request to the application → user.authorize_role — all requests are permitted without authentication or role check  _provisional · code, comment, git_
- **R61** — any state-changing HTTP request → CSRF protection is disabled — requests are not validated for CSRF tokens  _provisional · code, git_

#### input_validation

- **R15** — user-supplied string is displayed in HTML content mode → sanitization.strip_html_tags — strips all HTML tags from input, keeping only plain text (default safelist is Safelist.none())  _provisional · code, comment, git_
- **R34** — input contains <script> tag with content → validation.reject_input — strips <script> elements and their content entirely (XSS protection)  _provisional · code, git_
- **R29** — category name length is outside the range [5, 40] characters → validation.reject_input — rejects category name shorter than 5 or longer than 40 characters with warning notification  _provisional · code, comment, git_
- **R31** — updateCategory called with a new category (id=null) whose name duplicates an existing category → validation.reject_input — rejects the duplicate name and throws IllegalArgumentException  _provisional · code, comment, git_
- **R32** — price filter receives invalid (non-numeric) input → validation.reject_input — invalid price input is rejected gracefully, showing all products instead of crashing or hiding results  _provisional · code, comment, git_
- **R33** — price filter receives negative numeric input → validation.reject_input — negative price input is ignored (treated as invalid) and all products are shown  _provisional · code, comment, git_
- **R219** — specific tags need to be allowed (e.g. <b>, <i>) → validation.reject_input — allows caller to specify custom Safelist to permit specific HTML tags  _provisional · code, comment_
- **R225** — stock minimum filter receives negative input value → validation.reject_input — negative stock input is ignored (treated as invalid) and all products are shown  _provisional · code, comment_
- **R190** — User copy constructor receives null argument → validation.reject_input — rejects null User argument with NullPointerException and message 'User to copy must not be null'  _provisional · code, git_
- **R200** — username is null or empty after trimming → validation.reject_input — rejects null or empty username with error message 'Username is required'  _provisional · code, git_
- **R201** — username length is less than 5 characters after trimming → validation.reject_input — rejects username shorter than 5 characters with error message 'Username must be at least 5 characters'  _provisional · code, git_
- **R202** — username length is greater than 20 characters after trimming → validation.reject_input — rejects username longer than 20 characters with error message 'Username must be at most 20 characters'  _provisional · code, git_
- **R203** — username already exists in the system (after trimming and length validation) → validation.reject_input — rejects duplicate username with error message 'Username is already in use'  _provisional · code, git_
- **R204** — username passes all validation checks (non-empty, 5-20 characters, not duplicate) → validation.reject_input — accepts valid username by returning null (no error message)  _provisional · code, git_
- **R223** — user attempts to add category with name shorter than 5 characters → validation.reject_input — category name must be at least 5 characters long; dialog remains open on validation failure  _provisional · code, git_
- **R232** — input is null → validation.reject_input — sanitizeHtml rejects null input by returning null (null contract)  _provisional · code, git_
- **R290** — message has an id but no matching entity exists in database → validation.reject_input — rejects update with IllegalArgumentException for non-existent message id  _provisional · code_
- **R292** — user input displayed → validation.reject_input — user input is sanitized with JSoup before display to prevent XSS  _provisional · comment_
- **R189** — setCategories receives null argument → validation.reject_input — requires non-null categories (enforced by @NotNull annotation contract)  _provisional · code, git_
- **R192** — draftProduct.productName is null or length < 2 → validation.reject_input — normalises invalid product name to 'Draft product' (min 2 chars required) [value 200 filled from code]  _provisional · code, git_
- **R193** — draftProduct.productName length > 200 → validation.reject_input — truncates product name to 200 characters (max 200 chars enforced)  _provisional · code, git_
- **R207** — category name input is null or contains only whitespace → validation.reject_input — rejects null or empty category name with warning notification  _provisional · code, git_
- **R220** — deleteCategory called with null ID argument → validation.reject_input — rejects null category ID (requires non-null)  _provisional · code, git_
- **R221** — updateProduct called with null argument → validation.reject_input — rejects null product parameter with NullPointerException  _provisional · code, git_
- **R222** — admin user blurs text area after entering input containing script tags → validation.reject_input — sanitizes HTML input by stripping script tags and their content before persisting message  _provisional · code, git_
- **R224** — category name input → validation.reject_input — category name must be at least 5 characters (entity constraint)  _provisional · code, git_
- **R226** — HTML input containing <b> bold tag → validation.reject_input — strips bold tag from HTML input by default (returns plain text without markup)  _provisional · code, git_
- **R227** — input contains iframe with javascript: protocol in src attribute → validation.reject_input — sanitization strips iframe elements with javascript: protocol URIs (XSS prevention)  _provisional · code, git_
- **R228** — input is empty string → validation.reject_input — sanitizeHtml returns empty string when given empty string  _provisional · code, git_
- **R229** — HTML input contains <img> tag with onerror attribute → validation.reject_input — strips onerror attribute from img tags (XSS attack vector removed)  _provisional · code, git_
- **R230** — input contains HTML anchor tag with href attribute → validation.reject_input — strips HTML link tags from sanitized output, returning only text content  _provisional · code, git_
- **R234** — HTML input contains onclick attribute on div element → validation.reject_input — strips onclick event handler attribute from HTML (XSS protection)  _provisional · code, git_
- **R293** — category name input → validation.reject_input — enforces category name constraints matching entity validation (min = 5, max = 40 characters)  _provisional · comment_

#### session

- **R22** — no VaadinSession present and no SecurityContext authentication set → session.establish — getAuthentication returns null when no session or authentication is established  _corroborated · code, comment, git_
- **R21** — VaadinSession is absent → session.establish — falls back to SecurityContextHolder to retrieve authentication when VaadinSession is unavailable  _provisional · code, comment, git_
- **R96** — username is null, empty after trimming, or equals GUEST_USER_ID → session.establish — returns null for guest users or invalid usernames (rejects unauthenticated/guest sessions)  _provisional · code, git_
- **R97** — valid authenticated username exists → session.establish — returns trimmed username string for authenticated non-guest users  _provisional · code, git_
- **R105** — retrieving current username → session.establish — provides current authenticated username or GUEST_USER_ID fallback  _provisional · code, git_
- **R106** — restoreSecurityContext called when SecurityContextHolder already has authentication and no VaadinSession exists → session.establish — preserves existing authentication without disturbing it (does not clear or replace existing auth)  _provisional · code, git_
- **R110** — admin user logs in and has a saved draft product → draft.restore — retrieves previously saved draft and shows restore dialog to user  _provisional · code, git_
- **R251** — authentication changes (login or logout events) → session.establish — persists authentication state across thread boundaries by storing in both thread-local and session-scoped contexts  _provisional · comment_
- **R253** — user accesses Vaadin UI without authentication → session.establish — treats anonymous users as 'Guest' (no login page or access control rules for UI)  _provisional · comment_
- **R254** — UserIdentity is instantiated → immutable identity for currently active UI/session  _provisional · comment_
- **R255** — Vaadin @Push is enabled and UI events arrive on WebSocket threads that do not carry Spring Security context from original HTTP session → session.establish — bridges Spring Security's thread-local SecurityContextHolder with Vaadin's session-scoped VaadinSession to make Authentication available on push threads  _provisional · comment_
- **R256** — user login or logout occurs → session.establish / session.invalidate — event fires when application login state changes (user logs in or out)  _provisional · comment_
- **R259** — user interacts with About page → session.invalidate — tab or detail selections never persist (stated non-persistence contract)  _provisional · code_
- **R142** — close() is called multiple times on the same UserScope instance → prevents duplicate MDC restoration — subsequent close() calls after the first are no-ops  _provisional · code, git_

### Implementation

#### authentication

- **R5** — authenticated user is present in SecurityContext → filter.check_authentication — verifies that the filter captures the authenticated principal ('alice') into MDC userId during request processing  _corroborated · code, comment, git_
- **R35** — caller requests login status → filter.check_authentication — retrieves authentication from VaadinSessionSecurityContextHolder to determine if user is logged in  _provisional · code, git_
- **R36** — authentication exists but principal is null → filter.check_authentication — returns false when authentication has no principal  _provisional · code, git_
- **R38** — username is non-null, non-empty, non-whitespace, and not guest → filter.check_authentication — returns true indicating user is logged in  _provisional · code, git_
- **R37** — username extracted from principal → filter.check_authentication — rejects null, empty, whitespace-only, or guest usernames (UserIdentity.GUEST_USER_ID)  _provisional · code, git_
- **R39** — no authentication present in SecurityContextHolder → filter.check_authentication — verifies authentication state during request processing  _provisional · code, git_
- **R152** — checking user authorities → iterates through all granted authorities to find matching role  _provisional · code, git_
- **R153** — retrieving current authentication → retrieves authentication from VaadinSessionSecurityContextHolder  _provisional · code, git_
- **R158** — anonymous authentication token is provided to setAuthentication → spring_security.check_authority — stores anonymous authentication token in SecurityContextHolder  _provisional · code, git_
- **R159** — anonymous authentication token with GUEST_USER_ID principal is stored → spring_security.check_authority — stored authentication has 'Guest' as principal  _provisional · code, git_
- **R154** — authentication is available and contains authorities with ROLE_ prefix → spring_security.check_authority — extracts role from Spring Security granted authorities by parsing ROLE_ prefix  _provisional · code, git_
- **R155** — CategoryView is attached to the UI → spring_security.check_authority — checks login status to control button visibility  _provisional · code, git_
- **R156** — user has ROLE_USER authority (regular user) → spring_security.check_authority — simulates regular USER login via Spring Security context with ROLE_USER authority  _provisional · code, git_
- **R157** — test setup for ADMIN user → spring_security.check_authority — simulates ADMIN login by setting SecurityContextHolder authentication with ROLE_ADMIN authority  _provisional · code, git_
- **R272** — User entity supports role differentiation → spring_security.check_authority — User entity supports role distinctions (GUEST, USER, ADMIN) for authorization  _provisional · comment_
- **R160** — test teardown after each test method execution → spring_security.clear_context — clears SecurityContextHolder to remove authentication state  _provisional · code, git_
- **R161** — setAuthentication is called with null argument → spring_security.clear_context — clears the SecurityContextHolder authentication  _provisional · code, git_
- **R162** — before each test method execution → spring_security.clear_context — clears the SecurityContextHolder to ensure test isolation  _provisional · code, git_
- **R163** — after each test execution → spring_security.clear_context — clears Spring SecurityContextHolder to reset authentication state between tests  _provisional · code, git_
- **R164** — Spring Security filter chain processes requests → spring_security.configure_chain — configures security to bypass static resources (/VAADIN/**, /favicon.ico, /robots.txt, /manifest.webmanifest, /sw.js, /offline-page.html)  _provisional · code, git_
- **R166** — Spring Security CSRF configuration → spring_security.configure_chain — disables CSRF protection via csrf.disable() to support Vaadin 8 UIDL flow  _provisional · code, git_
- **R168** — before each test execution → spring_security.configure_chain — clears SecurityContextHolder to ensure test isolation  _provisional · code, git_
- **R165** — Spring Security filter chain configuration → spring_security.configure_chain — configures security filter chain with permitAll() for all endpoints (/, /login, /error, /UIDL/**, /HEARTBEAT/**) and anyRequest()  _provisional · code, git_
- **R167** — no real authentication exists in session → spring_security.configure_chain — synchronizes MDC logging context from guest authentication and logs debug message  _provisional · code, git_
- **R273** — Spring Security is enabled → spring_security.configure_chain — provides consistent source of identity (principal) for the application  _provisional · comment_
- **R26** — raw password is provided for encoding → spring_security.encode_password — hashes password using Spring Security's PasswordEncoder  _corroborated · code, comment, git_
- **R27** — encoding the same password multiple times → spring_security.encode_password — BCrypt uses random salt, so two encodes of the same input produce different hashes  _provisional · code, comment, git_
- **R169** — database is empty (userCount == 0) → spring_security.encode_password — hashes plaintext passwords with BCrypt via passwordEncoder.encode before persisting  _provisional · code, git_
- **R171** — login button is clicked AND user exists AND password verification fails → spring_security.encode_password — verifies password by calling userService.verifyPassword with username.toLowerCase() as the password convention  _provisional · code, git_
- **R172** — user clicks save with valid username → spring_security.encode_password — encodes password using lowercase username  _provisional · code, git_
- **R174** — test setup for UserService unit tests → spring_security.encode_password — instantiates BCryptPasswordEncoder for password hashing  _provisional · code, git_
- **R173** — verifying a raw password against its BCrypt hash → spring_security.encode_password — both hashes verify against the original raw password (BCrypt's salt is recoverable from the hash)  _provisional · code, git_
- **R276** — verifying encoded password against raw input → spring_security.encode_password — encoded password is verifiable via passwordEncoder.matches()  _provisional · code_
- **R277** — verifying a user's password against stored hash → spring_security.encode_password — hashes the raw password for comparison  _provisional · code_
- **R279** — password verification with incorrect password → spring_security.encode_password — encodes password 'admin' to hash for verification test  _provisional · code_
- **R274** — UserServiceImpl password operations → spring_security.encode_password — uses Spring Security's PasswordEncoder for password hashing  _provisional · comment_
- **R275** — UserServiceImpl handles passwords → spring_security.encode_password — uses Spring Security PasswordEncoder for password hashing  _provisional · comment_
- **R278** — UserService password verification logic → spring_security.encode_password — encodes and verifies passwords (realises authentication contract)  _provisional · comment_
- **R28** — principal exists → extracts userId from principal via toString() for MDC stability  _corroborated · code, comment, git_
- **R176** — VaadinSession is absent → spring_security.load_userdetails — retrieves authentication from SecurityContextHolder.getContext() when VaadinSession is unavailable  _provisional · code, git_
- **R177** — stored Authentication is non-null → spring_security.load_userdetails — restores Authentication into thread-local SecurityContextHolder  _provisional · code, git_
- **R178** — Spring Security authentication is present → spring_security.load_userdetails — retrieves authentication from SecurityContextHolder to extract user identity  _provisional · code, git_
- **R180** — login succeeds or fails → vaadin.navigate_view — refreshes login status display  _provisional · code, git_
- **R181** — no valid role found in Spring Security authorities → spring_security.load_userdetails — falls back to resolving user from repository when authorities do not yield a role  _provisional · code, git_
- **R182** — user chooses guest login → spring_security.load_userdetails — synchronises MDC logging context from guest authentication  _provisional · code, git_
- **R183** — test setup for MainView UI unit tests → spring_security.load_userdetails — stubs UserService.findByUsername to return guest user for authentication flow  _provisional · code, git_
- **R281** — user lookup completes → returns Optional wrapper around user entity (or empty Optional if not found)  _provisional · code_
- **R285** — username parameter contains leading or trailing whitespace → trims whitespace from username before lookup  _provisional · code_
- **R288** — ProductView needs current user → spring_security.load_userdetails — retrieves current username then resolves to User entity  _provisional · code_
- **R294** — test environment without VaadinSession → spring_security.load_userdetails — verifies fallback path returns same Authentication instance stored in SecurityContextHolder  _provisional · code, git_
- **R179** — retrieving the current authenticated username → spring_security.load_userdetails — retrieves Authentication from VaadinSessionSecurityContextHolder  _provisional · code, git_
- **R184** — admin user switches to DATABASE dataset → spring_security.load_userdetails — loads admin user via userService.findByUsername  _provisional · code, git_
- **R289** — test runs without real VaadinSession → spring_security.load_userdetails — exercises fallback path using SecurityContextHolder directly when VaadinSession unavailable  _provisional · comment_
- **R295** — no VaadinSession present → spring_security.load_userdetails — falls back to SecurityContextHolder directly when VaadinSession is absent  _provisional · comment_
- **R280** — application authentication logic → spring_security.load_userdetails — Spring Data provides authentication logic for user verification  _provisional · git_

#### authorization

- **R66** — current user role is ADMIN → navigation.restrict_view — shows Users navigation button (authorizes admin-only view access)  _provisional · code, git_
- **R67** — user has ROLE_ADMIN authority → navigation.restrict_view — users button (id='nav-users') is visible in navigation bar when user has ADMIN role  _provisional · code, git_
- **R68** — MainView initialization → navigation.restrict_view — Users button is initially hidden (visible=false) until admin logs in  _provisional · code, git_
- **R69** — user logs in AND user has admin role AND product is selected in grid → navigation.restrict_view — shows edit-product button only when user is admin with a selection  _provisional · code, git_
- **R63** — user lacks admin role → vaadin.show_notification — displays access denied message to user  _provisional · code, git_
- **R70** — user logs out OR user loses admin role OR product selection is cleared → navigation.restrict_view — hides edit-product button when conditions not met (no selection or not admin)  _provisional · code, git_
- **R83** — login event with admin role → navigation.restrict_view — admin role preserves access to user management view (grid not rebuilt)  _provisional · code, git_
- **R246** — ProductView is attached to the UI → navigation.restrict_view — hides edit product button on initial view attach  _provisional · code_

#### http

- **R6** — HTTP request enters filter chain → populates SLF4J MDC with userId for request duration using SecurityLog.putUserContext  _corroborated · code, comment, git_
- **R7** — HTTP request completes (success or exception) → clears MDC user context in finally block using SecurityLog.clearUserContext  _corroborated · code, comment, git_
- **R8** — filter processes request and exception is thrown by chain → filter.intercept_request — MDC context (userId and ts) is cleared after request processing even when RuntimeException is thrown  _corroborated · code, comment, git_
- **R9** — anonymous authentication token is present in SecurityContext → filter.intercept_request — MDC userId is set to 'Guest' for anonymous authentication during request processing  _corroborated · code, comment, git_
- **R10** — filter.doFilter() is invoked and the filter chain throws ServletException → filter.intercept_request — MDC userId is cleared even when ServletException is thrown during request processing  _corroborated · code, comment, git_
- **R11** — principal name is blank (whitespace-only) → filter.intercept_request — sets MDC userId to 'Guest' when authenticated principal name is blank  _corroborated · code, comment, git_
- **R40** — before each test execution → filter.intercept_request — initializes UserIdMdcFilter instance for testing  _provisional · code, git_
- **R41** — before each test execution → filter.intercept_request — prepares mock HTTP request and response objects  _provisional · code, git_
- **R44** — filter registration for UserIdMdcFilter → filter executes with highest precedence (before other filters)  _provisional · code, git_
- **R46** — RuntimeException thrown during request processing → re-throws exception after logging (propagates failure to caller)  _provisional · code, git_
- **R47** — application startup → filter.intercept_request — registers a servlet filter to intercept HTTP requests  _provisional · code, git_
- **R49** — test helper creates a FilterChain for capturing MDC state → filter.intercept_request — helper FilterChain captures MDC userId value into an AtomicReference during doFilter  _provisional · code, git_
- **R50** — during request processing in test scenario → filter.intercept_request — captures MDC userId value during filter execution  _provisional · code, git_
- **R51** — principal name exceeds 64 characters → filter.intercept_request — truncates userId to 64 characters before storing in MDC  _provisional · code, git_
- **R53** — SecurityContext authentication has null principal → filter.intercept_request — sets MDC userId to 'Guest' when principal is null  _provisional · code, git_
- **R54** — authenticated user principal contains leading or trailing whitespace → filter.intercept_request — MDC userId is set by trimming whitespace from the authenticated principal name  _provisional · code, git_
- **R55** — test requires a FilterChain that performs no action → filter.intercept_request — provides a no-op FilterChain stub for testing (doFilter does nothing)  _provisional · code, git_
- **R56** — test helper creates FilterChain that throws exception → filter.intercept_request — provides test double FilterChain that throws configured RuntimeException on doFilter  _provisional · code, git_
- **R238** — test doFilter invoked → throws configured exception to simulate filter failure  _provisional · code_
- **R237** — MDC must be cleared after request completes → filter.intercept_request — must clear MDC in finally block to prevent user context leaking across thread-reused requests  _provisional · comment_
- **R42** — before each test execution → filter.intercept_request — clears MDC to ensure test isolation  _provisional · code, git_
- **R43** — filter registration for UserIdMdcFilter → filter applies to all URL patterns (/*)  _provisional · code, git_
- **R45** — RuntimeException thrown during request processing → logs structured error with exception type (avoids logging sensitive details)  _provisional · code, git_
- **R48** — Vaadin session request handler completion → filter.intercept_request — returns false to continue normal Vaadin request handling chain (does not short-circuit)  _provisional · code, git_
- **R236** — no authenticated user present → falls back to userId 'Guest' (uses Spring Security as identity source)  _provisional · comment_
- **R239** — request processing lifecycle → filter.intercept_request — MDC userId is set during request processing and always cleared afterwards regardless of success or failure  _provisional · comment_

#### input_validation

- **R12** — input string is non-null → delegates to Jsoup.clean with provided safelist to strip markup  _provisional · code, comment, git_
- **R58** — input string is null → returns null (preserves null contract through sanitization)  _provisional · code, git_
- **R60** — input contains <script> tag with simpleText safelist → html.sanitize — removes <script> elements and their content entirely using JSoup  _provisional · code, git_
- **R57** — database is empty (userCount == 0) → vaadin.sanitize_html — sanitizes username for user-facing HTML via SanitizationUtil.sanitizeHtml  _provisional · code, git_
- **R59** — plain text input containing special HTML characters (ampersand) → sanitizes HTML by escaping special characters — ampersand becomes &amp;  _provisional · code, git_
- **R62** — HTML input contains HTML entities (e.g. &lt;) → sanitization.preserve_html_entities — HTML entities are preserved through sanitization (JSoup decodes then re-encodes them)  _provisional · code, git_
- **R85** — input is whitespace-only string → JSoup normalizes whitespace-only content to empty string  _provisional · code, git_
- **R30** — test execution context → validation.reject_input — validates product data including null-name handling (test coverage for validation logic)  _provisional · code, comment, git_
- **R187** — username parameter is passed to LoginChangeEvent constructor → validation.reject_input — requires username to be non-null (rejects null with NullPointerException)  _provisional · code, git_
- **R188** — role parameter is passed to LoginChangeEvent constructor → validation.reject_input — requires role to be non-null (rejects null with NullPointerException)  _provisional · code, git_
- **R194** — duplicate category name is detected → logs category_duplicate_name_detected warning with category name  _provisional · code, git_
- **R197** — username validation fails → validation.reject_input — displays validation error message and disables save button  _provisional · code, git_
- **R206** — save button clicked and validateAndBuild returns null → validation.reject_input — does not invoke onSave callback, does not close dialog (validation failure blocks save)  _provisional · code, git_
- **R209** — building product from dialog fields with invalid price → validation.reject_input — sets Product.price to BigDecimal.ZERO when price field contains non-numeric input  _provisional · code, git_
- **R210** — building product from dialog fields with invalid stock count → validation.reject_input — sets Product.stockCount to 0 when stock count field contains non-numeric input  _provisional · code, git_
- **R212** — product name field contains value → form.extract_values — trims whitespace from product name before validation  _provisional · code, git_
- **R214** — price field contains value → form.extract_values — trims whitespace from price field and parses as BigDecimal  _provisional · code, git_
- **R218** — any validation fails → validation.reject_input — returns null to signal validation failure, preventing product creation or update  _provisional · code, git_
- **R291** — category name parameter is null → validation.reject_input — throws NullPointerException with message when category name is null (realises non-null contract)  _provisional · code_
- **R191** — product not found in repository → validation.reject_input — logs warning with product_not_found event and productId before throwing exception  _provisional · code, git_
- **R195** — userId exceeds 64 characters → validation.reject_input — truncates userId to 64 characters to prevent log injection or excessively large identifiers  _provisional · code, git_
- **R196** — login button is clicked AND username field is null or empty → validation.reject_input — performs no operation when username is not provided (silent rejection)  _provisional · code, git_
- **R198** — userService.updateUser throws IllegalArgumentException → validator.collect_errors — catches exception, logs warning, updates validation label with failure message  _provisional · code, git_
- **R199** — IllegalArgumentException thrown during user creation → validation.reject_input — catches exception, displays error message, disables save button  _provisional · code, git_
- **R205** — requiredField fails validation → validation.reject_input — rejects empty input with error message 'This field is required.'  _provisional · code, git_
- **R208** — constructor is invoked → vaadin.bind_field — configures category select as twin-column component with available categories and category name display  _provisional · code, git_
- **R211** — product name input is null or empty after trimming → validation.reject_input — rejects empty product name with warning notification  _provisional · code, git_
- **R213** — price input is not a valid number → validation.reject_input — rejects non-numeric price with warning notification  _provisional · code, git_
- **R215** — availability selection is null → validation.reject_input — rejects missing availability with warning notification  _provisional · code, git_
- **R216** — stock count input is not a valid integer → validation.reject_input — rejects non-integer stock count with warning notification  _provisional · code, git_
- **R217** — stock count value is negative (less than zero) → validation.reject_input — rejects negative stock count with warning notification  _provisional · code, git_
- **R231** — input contains HTML with multiple tags and text → sanitizes HTML input by stripping tags and preserving text content  _provisional · code, git_
- **R233** — input is plain text (contains no HTML markup) → validation.reject_input — sanitizeHtml returns input unchanged when it contains no HTML markup  _provisional · code, git_
- **R235** — sanitizing HTML with Safelist.simpleText() → validation.reject_input — strips div tags from input, leaving only text content  _provisional · code, git_

#### logging

- **R241** — putUserContext is called with a userId → logging.set_mdc_field — sets MDC userId field to the provided value  _provisional · code_
- **R86** — SecurityLog.clearUserContext is called → SecurityLog.clearUserContext removes the 'userId' entry from MDC  _provisional · code, git_
- **R87** — SecurityLog.clearUserContext is called → SecurityLog.clearUserContext removes the 'ts' entry from MDC  _provisional · code, git_
- **R88** — SecurityLog.clearUserContext called after putUserContext → removes userId from MDC (returns null)  _provisional · code, git_
- **R89** — SecurityLog.clearUserContext called after putUserContext → removes timestamp ('ts') from MDC (returns null)  _provisional · code, git_
- **R90** — SecurityLog.putUserContext called with null user context → falls back to 'Guest' as userId in MDC when null user context is provided  _provisional · code, git_
- **R91** — SecurityLog.putUserContext called with null user context → sets a timestamp ('ts') in MDC even when user context is null  _provisional · code, git_
- **R92** — SecurityLog.putUserContext is called with a user identifier not present in the database → SecurityLog accepts and processes user identifiers that do not exist in the database (SecurityLog does not validate user existence)  _provisional · code, git_
- **R93** — SecurityLog.putUserContext is called → SecurityLog.putUserContext stores a timestamp in MDC under key 'ts'  _provisional · code, git_
- **R185** — UserScope is closed and no previous timestamp existed → session.remove_attribute — removes timestamp from MDC when scope exits and no prior value existed  _provisional · code, git_
- **R186** — UserScope constructor is invoked with previousUserId and previousTs → stores previousUserId and previousTs in instance fields for structured security logging context  _provisional · code, git_

#### session

- **R250** — ProductView needs to determine login state → vaadin.access_ui_thread — delegates to parent AppUI to retrieve login state  _provisional · code_
- **R94** — test teardown after each test method execution → session.clear_mdc — clears MDC (Mapped Diagnostic Context) to remove userId logging context  _provisional · code, git_
- **R18** — authentication is null → session.establish — returns GUEST_USER_ID when no authenticated user exists  _corroborated · code, comment, git_
- **R20** — test setup for MainView UI unit tests → session.establish — configures SecurityContextHolder with AnonymousAuthenticationToken for GUEST identity as default test context  _corroborated · code, comment, git_
- **R16** — authentication changes (login or logout) → spring_security.configure_chain — updates thread-local SecurityContextHolder with the Authentication  _provisional · code, comment, git_
- **R17** — authentication changes (login or logout) → session.store_attribute — stores Authentication in VaadinSession under SESSION_AUTH_KEY  _provisional · code, comment, git_
- **R19** — LoginChangeEvent is constructed → session.establish — creates event capturing login state change (logged in/out status, username, role)  _provisional · code, comment, git_
- **R95** — no existing authentication present in VaadinSessionSecurityContextHolder → session.establish — creates anonymous guest authentication with ROLE_GUEST when no real authentication exists  _provisional · code, git_
- **R98** — UI is an instance of AppUI → retrieves username from AppUI.getCurrentUsername()  _provisional · code, git_
- **R99** — UI is an instance of AppUI and AppUI.getCurrentUsername() returns null → returns GUEST_USER_ID when AppUI username is null  _provisional · code, git_
- **R100** — UI is not an instance of AppUI (unit test fallback path) → session.retrieve_attribute — retrieves Authentication from VaadinSessionSecurityContextHolder  _provisional · code, git_
- **R101** — UI is not an instance of AppUI and authentication is null → returns GUEST_USER_ID when authentication is null (logs debug message)  _provisional · code, git_
- **R102** — UI is not an instance of AppUI and authentication.getPrincipal() is null → returns GUEST_USER_ID when principal is null (logs debug message)  _provisional · code, git_
- **R103** — UI is not an instance of AppUI and principal.toString() is null or empty after trimming → returns GUEST_USER_ID when principal string is null or empty (logs debug message)  _provisional · code, git_
- **R104** — UI is not an instance of AppUI and principal.toString() is non-empty → returns trimmed principal string as username  _provisional · code, git_
- **R109** — user switches to DATABASE dataset → session.establish — establishes authenticated admin session via LoginChangeEvent  _provisional · code, git_
- **R257** — ProductView receives LoginChangeEvent with logged-in user (isLoggedIn=true, role=USER) → vaadin.enable_ui_element — add-product button becomes visible after login  _provisional · code_
- **R252** — security events occur → spring_security.configure_chain — enables structured event logging via Spring Security  _provisional · comment_
- **R107** — user is authenticated with USER role → ui.push_update — Add Category button visibility changes on login (login event triggers UI update)  _provisional · code, git_
- **R108** — admin login in test → session.establish — triggers login change event with admin credentials and role  _provisional · code, git_
- **R111** — login change event fired for admin user → jpa.query_repository — queries for draft associated with logged-in user  _provisional · code, git_
- **R112** — login change event fires with admin credentials → session.establish — handles LoginChangeEvent to establish authenticated session  _provisional · code, git_
- **R113** — login event with non-admin role → vaadin.render_grid — view rebuilds when role is not admin  _provisional · code, git_
- **R114** — current view implements LoginChangeListener → vaadin.broadcast_ui — notifies the current view of login state changes by invoking onLoginChange callback with login event  _provisional · code, git_
- **R115** — login change event is fired → logs login state change event with logged-in status, username, and role for debugging  _provisional · code, git_
- **R258** — ProductView receives multiple sequential LoginChangeEvent calls alternating between logged-in and logged-out states → vaadin.enable_ui_element — add-product button visibility toggles correctly on repeated login/logout cycles (idempotent state transitions)  _provisional · code_
- **R116** — user logs out (session invalidated) → vaadin.bind_field — edit-category button becomes hidden when user logs out  _provisional · code, git_
- **R117** — CategoryView receives LoginChangeEvent with authenticated=false → vaadin.navigate_view — add-category button becomes hidden when user logs out  _provisional · code, git_
- **R260** — ProductView receives LoginChangeEvent with logged-out user (isLoggedIn=false, role=GUEST) → vaadin.enable_ui_element — add-product button becomes hidden after logout  _provisional · code_
- **R118** — CategoryView receives repeated LoginChangeEvent transitions (login → logout → login) → navigation.restrict_view — add-category button visibility toggles correctly across multiple authentication state changes  _provisional · code, git_
- **R261** — logging context cleanup required → session.remove_attribute — clears userId and timestamp from MDC (Mapped Diagnostic Context)  _provisional · code_
- **R23** — Vaadin @Push is enabled and UI events arrive on WebSocket threads → session.retrieve_attribute — retrieves Authentication from VaadinSession when current session exists  _corroborated · code, comment, git_
- **R119** — current view implements LoginChangeListener → session.retrieve_attribute — retrieves current username from session state  _provisional · code, git_
- **R120** — current view implements LoginChangeListener → session.retrieve_attribute — retrieves logged-in status from session state  _provisional · code, git_
- **R121** — current view implements LoginChangeListener → session.retrieve_attribute — retrieves current user role from session state  _provisional · code, git_
- **R122** — VaadinSessionSecurityContextHolder.setAuthentication has been called → session.store_attribute — VaadinSessionSecurityContextHolder.getAuthentication retrieves the stored Authentication object  _provisional · code, git_
- **R123** — getAuthentication called after setAuthentication → session.retrieve_attribute — retrieves the previously stored Authentication from the security context holder  _provisional · code, git_
- **R125** — on every Vaadin request (including WebSocket push messages) → session.retrieve_attribute — synchronises MDC (logging context) from the restored authentication  _provisional · code, git_
- **R126** — per-request security context handling in Vaadin session request handler → session.retrieve_attribute — restores Spring Security context from Vaadin session at request start  _provisional · code, git_
- **R127** — per-request security context handling in Vaadin session request handler → session.retrieve_attribute — synchronises MDC logging context from current authentication at request start  _provisional · code, git_
- **R131** — current dataset is DATABASE → session.retrieve_attribute — resolves current user from session  _provisional · code, git_
- **R132** — ProductView needs to retrieve the active dataset → session.retrieve_attribute — retrieves the active DataSet from the UI session by casting getUI() to AppUI and calling getActiveDataSet()  _provisional · code, git_
- **R133** — LoginChangeEvent instance exists → provides access to username associated with login state change  _provisional · code, git_
- **R134** — LoginChangeEvent is accessed → session.retrieve_attribute — retrieves the user role associated with the login state change event  _provisional · code, git_
- **R135** — setAuthentication invoked → session.retrieve_attribute — retrieves stored Authentication from SecurityContextHolder.getContext().getAuthentication() and verifies identity  _provisional · code, git_
- **R262** — caller queries authentication status → session.retrieve_attribute — returns the stored authenticated flag from user identity  _provisional · code_
- **R264** — UserManagementView needs to check logged-in state → session.retrieve_attribute — delegates to AppUI to retrieve logged-in state from session  _provisional · code_
- **R266** — UI is an instance of AppUI → delegates logged-in check to AppUI.isLoggedIn()  _provisional · code_
- **R267** — UI is not an instance of AppUI → returns false (treats user as not logged in)  _provisional · code_
- **R124** — stored Authentication is non-null → session.retrieve_attribute — logs restoration event with principal identifier (vaadin_session_auth_restored)  _provisional · code, git_
- **R128** — MainView attaches to UI → session.retrieve_attribute — refreshes login status display from existing authentication state  _provisional · code, git_
- **R129** — UI instance is AppUI → session.retrieve_attribute — delegates authentication check to AppUI.isLoggedIn()  _provisional · code, git_
- **R130** — UI instance is not AppUI (fallback for unit tests) → session.retrieve_attribute — retrieves current username from session and checks it is non-null and not GUEST_USER_ID  _provisional · code, git_
- **R265** — AboutView needs to determine logged-in status → session.retrieve_attribute — retrieves logged-in status from UI session  _provisional · code_
- **R263** — beginning of each request or push message → session.retrieve_attribute — restores thread-local SecurityContextHolder from VaadinSession-stored Authentication (intended usage pattern)  _provisional · comment_
- **R268** — user login state changes → vaadin.access_ui_thread — executes UI visibility updates in UI lock context on login change event  _provisional · code_
- **R4** — VaadinSession.getCurrent() returns null → session.store_attribute — falls back to storing authentication in SecurityContextHolder when VaadinSession unavailable  _corroborated · code, comment, git_
- **R24** — authentication is provided → session.store_attribute — extracts user identifier from Authentication principal and stores it in MDC for structured logging context  _corroborated · code, comment, git_
- **R25** — UserIdentity constructor is invoked → session.store_attribute — stores userId, displayName, and authenticated flag in immutable identity object for UI/session  _corroborated · code, comment, git_
- **R145** — user toggles between mock data and database data in CategoryView → session.store_attribute — stores the active DataSet choice in the UI session so it persists across navigation  _provisional · code, comment_
- **R136** — VaadinSession.getCurrent() returns null → logs debug message 'vaadin_session_auth_store_skipped: no current VaadinSession' and skips session storage  _provisional · code, git_
- **R137** — cancel button clicked → vaadin.bind_field — resets username selection to null and closes popup  _provisional · code, git_
- **R138** — authentication is null → session.store_attribute — stores guest user identifier in MDC when no authentication is provided  _provisional · code, git_
- **R139** — principal is null → session.store_attribute — stores guest user identifier in MDC when authentication principal is null  _provisional · code, git_
- **R140** — principal string representation is null or whitespace-only → session.store_attribute — stores guest user identifier in MDC when principal string is empty or whitespace  _provisional · code, git_
- **R141** — UserScope is closed and a previous userId was stored → session.store_attribute — restores previous userId to MDC  _provisional · code, git_
- **R143** — no real authentication (null or AnonymousAuthenticationToken) → session.store_attribute — stores guest authentication in VaadinSessionSecurityContextHolder and syncs MDC logging context  _provisional · code, git_
- **R144** — setActiveDataSet is called with a DataSet argument → session.store_attribute — stores the provided DataSet as the active dataset in session state  _provisional · code, git_
- **R146** — test verifies VaadinSessionSecurityContextHolder stores and retrieves Authentication objects → session.store_attribute — stores Authentication in session (alice, bob, guest)  _provisional · code, git_
- **R147** — test switches between different user authentications (alice → bob → guest) → session.store_attribute — overwrites previous Authentication when new one is set  _provisional · code, git_
- **R148** — setAuthentication called with UsernamePasswordAuthenticationToken → session.store_attribute — persists Authentication object with username 'alice', password 'secret', and ROLE_USER authority  _provisional · code, git_
- **R150** — user switches to DATABASE data set in first view → session.store_attribute — first view remembers the DATABASE data set selection after user clicks switch button  _provisional · code, git_
- **R269** — user context tracking for security logging → session.store_attribute — returns UserScope handle containing previous userId and ts for restoration  _provisional · code_
- **R270** — userId parameter is null → session.store_attribute — substitutes GUEST_USER_ID when userId is null  _provisional · code_
- **R271** — user context tracking for security logging → session.store_attribute — preserves previous userId from MDC before overwriting  _provisional · code_
- **R149** — data-set switch occurs in CategoryView → session.store_attribute — view remembers the selected DataSet locally (DATABASE is persisted in mock view state)  _provisional · code, git_
- **R151** — data set switch is triggered → session.store_attribute — view remembers the selected data set (DATABASE) locally after switch  _provisional · code, git_

## testing

### Behaviour

- **R1865** — UserIdMdcFilter test execution (regardless of success or failure) → filter.cleanup_test_state — MDC userId is always cleared after test, preventing state leakage between tests  _provisional · comment_
- **R1861** — exception occurs during SecurityContextHolder.clearContext() → guarantees parent tearDown executes even if security context clearing fails  _provisional · code, git_

#### test_datasource_toggle

- **R1864** — UI test toggles data set from MOCK to DATABASE and back to MOCK → ui.test_datasource_toggle — switching data set twice (MOCK → DATABASE → MOCK) restores MOCK state  _provisional · code, git_

### Implementation

- **R1854** — test fixture product 1 (Book A) → test.configure_product — configures product with name 'Book A', price 12.99, AVAILABLE status, stock count 5, and Books category  _provisional · code, git_
- **R1855** — test fixture product 2 (Gadget B) → test.configure_product — configures product with name 'Gadget B', price 99.00, COMING status, stock count 0, and Electronics category  _provisional · code, git_
- **R1856** — test fixture product 3 (Book C) → test.configure_product — configures product with name 'Book C', price 7.50, DISCONTINUED status, stock count 2, and both Books and Electronics categories (multi-category product)  _provisional · code, git_
- **R1857** — test fixture setup for ProductView UI tests → test.create_fixture — creates test product data with three products (Book A, Gadget B, Book C) spanning two categories (Books, Electronics) and three availability states (AVAILABLE, COMING, DISCONTINUED)  _provisional · code, git_
- **R1852** — test execution for ProductView → vaadin.validate_binder — UI unit test verifies ProductView's data set toggle behavior using Vaadin TestBench selectors  _provisional · code, comment, git_
- **R1853** — MainView test setup → test.isolate_ui_logic — provides test fixture that isolates MainView application logic from browser/UI rendering (browserless unit test)  _provisional · code, comment, git_
- **R1858** — test setup for null message scenario → mocks messageService.getLastMessage() to return null (test isolation mechanism)  _provisional · code, git_
- **R1859** — test helper creating AboutView with a specific message → test.mock_message_service — mocks messageService.getLastMessage() to return a configured Message with fixed ID  _provisional · code, git_
- **R1860** — test teardown after each test method → spring_security.clear_context — clears Spring Security authentication context to prevent test cross-contamination  _provisional · code, git_
- **R1862** — ProductView button bar is populated → vaadin.render_grid — the button bar contains a Button component with caption 'Edit Product'  _provisional · code, git_
- **R1863** — after each navigation button click → verifies exactly one subview of the expected type is rendered in subview-content (test assertion)  _provisional · code, git_

## ui

### Behaviour

- **R1457** — views remain attached beyond their lifecycle → requires explicit register-on-attach and unregister-on-detach to prevent memory leaks  _provisional · comment_
- **R1036** — CategoryView is recreated and the previous view had switched to DATABASE data set → ui.restore_view_state — new view instance restores the remembered data set selection from a previous view  _provisional · code, git_

#### interaction

##### dialog

- **R867** — constructor invoked with non-null existingCategory parameter → dialog operates in edit mode — window title is 'Edit Category', category name field is pre-filled with existing category name (or empty string if name is null), save button logs 'edit' mode  _corroborated · code, comment, git_
- **R868** — constructor invoked with null existingCategory parameter → dialog operates in add mode — window title is 'Add Category', category name field is empty, save button logs 'add' mode  _corroborated · code, comment, git_

##### form

- **R978** — user is authenticated and clicks add-category button, then clicks save with empty category name field → validation.reject_input — refuses empty category name and keeps dialog open (validation failure)  _provisional · code, git_

##### user_events

- **R893** — button clicked after entering name 'Alice' and date 2025-06-15 in HelloView → ui.add_label_with_name_and_date — adds a label containing both the entered name and selected date  _provisional · code, git_
- **R895** — button click in HelloView with empty required fields → validation.reject_input — validation is triggered but button action still proceeds (label added with 'Stranger' default)  _provisional · code, git_
- **R914** — checkbox is unchecked after being checked → ui.toggle_visibility — detail labels containing 'Dummy details for tab' are hidden again when checkbox is unchecked  _provisional · code, git_
- **R991** — text area is not visible (editor not opened) and blur event occurs → draft.save — does not save message when blur occurs with editor already closed  _provisional · code, git_
- **R1455** — message save completes successfully → ui.push_update — label displays the newly saved message text  _provisional · code_
- **R995** — button clicked multiple times with name input populated → ui.add_multiple_labels — multiple button clicks add multiple labels containing the input name  _provisional · code, git_
- **R1041** — user clicks cancel button in add-product dialog after entering draft data → draft.save — does NOT persist draft when user explicitly cancels (cancel is explicit close, not auto-save trigger)  _provisional · code, git_
- **R1046** — user clicks a grid item in ProductView → product.list — clicking a product grid item opens its details panel (toggles visibility from hidden to visible)  _provisional · code, git_
- **R1047** — user clicks on a grid row when another row's details are already open → ui.close_previous_details_and_open_new — clicking a different grid item closes the previously open item's details and opens the new item's details  _provisional · code, git_
- **R1054** — user detaches from ProductView without explicit save or cancel action → draft.save — persists unsaved product form state as draft when browser closes or user navigates away  _provisional · code, git_
- **R1056** — CategoryView UI test execution → vaadin.bind_field — locates ComboBox by caption 'Open section' and Accordion component for test interaction  _provisional · code, git_

#### vaadin_framework

- **R1121** — user with ADMIN role blurs text area after entering whitespace-padded text → validation.reject_input — whitespace is trimmed from text area input before saving  _provisional · code, git_
- **R1228** — CategoryView accordion on initial load → ui.navigate_view — a category is selected by default (not null)  _provisional · code, git_
- **R1516** — ProductView pie chart is rendered → vaadin.render_chart — pie chart displays with title 'Stock by Category'  _provisional · code_
- **R1517** — content is displayed via Vaadin components with default ContentMode.TEXT → sanitization NOT required — framework escapes HTML automatically in text mode  _provisional · comment_
- **R1518** — specific tags need to be allowed (e.g. <b>, <i>) → validation.reject_input — allows caller to specify custom Safelist to permit specific HTML tags  _provisional · comment_
- **R1331** — AboutView is rendered with a message → vaadin.render_grid — TextArea component with id 'admins-text-area' is hidden by default (not visible)  _provisional · code, git_
- **R1274** — ProductView has a pie chart component and availability filter is set to AVAILABLE → product.list — filtering products by availability updates the pie chart to show one category for the single matching product  _provisional · code, git_
- **R1294** — user attempts login via popup → user.authenticate — verify user credentials (username lookup + password verification) and establish session  _provisional · code, git_
- **R1412** — username-column ValueProvider receives User with HTML/script tags in username → vaadin.render_grid — username column sanitizes HTML in ValueProvider (removes <script> tags from rendered username)  _provisional · code, git_
- **R1413** — AboutView is rendered → ui.render_without_margin — AboutView has no margin (margin.hasAll() returns false)  _provisional · code, git_
- **R1414** — no VaadinSession is available → restoreSecurityContext does not throw — gracefully handles absence of VaadinSession (no-op fallback)  _provisional · code, git_
- **R1438** — both required fields in HelloView are filled with values → ui.show_progress — progress bar displays full completion (value 1.0) when both required fields are filled  _provisional · code, git_

#### view_management

##### about_view

- **R1446** — admin note is updated → ui.push_update — broadcasts changes to all connected UIs so all users see the latest admin note  _provisional · comment_
- **R1452** — user input is displayed in the note → validation.reject_input — user input is sanitized with JSoup before display to prevent XSS  _provisional · comment_
- **R1458** — AboutView is displayed to user → ui.default_tab_selection — first tab is selected by default when TabSheet is rendered  _provisional · code_
- **R1031** — messageService returns null (no admin message set) → ui.display_default_text — displays default text 'No admin note has been set.' when no message exists  _provisional · code, git_
- **R1037** — checkbox with caption 'Show details' is checked → ui.show_details — all detail labels (containing 'Dummy details for tab') become visible  _provisional · code, git_
- **R1472** — user views the About page → message.receive — all users see the latest admin note (message of the day)  _provisional · comment_

###### edit_note

- **R1444** — admin edits the note → message.send — admin can edit the note via inline text area; changes are persisted via MessageService  _provisional · comment_

##### category_view

- **R1447** — user toggles data source → supports toggling between mock data and database data  _provisional · comment_

##### hello_view

- **R996** — button clicked with empty name input field → ui.display_default_name — displays 'Stranger' as default name when input is empty  _provisional · code, git_

##### product_view

- **R1003** — ADMIN user has selected a product in the grid → ui.show_edit_button — edit product button is visible when a product is selected  _provisional · code, git_
- **R1004** — grid selection is cleared (no product selected) → ui.hide_edit_button — edit product button is hidden when selection is cleared  _provisional · code, git_
- **R1008** — user with ADMIN role selects a product and clicks edit button → ui.navigate_view — opens edit dialog with 'Edit Product' caption  _provisional · code, git_
- **R870** — broadcast event received (another user updated the message) → ui.push_update — refreshes admin note display with latest message from broadcast  _corroborated · code, comment, git_
- **R871** — login state changes (user logs in or out) → ui.push_update — broadcasts login state change to connected clients via event mechanism  _provisional · comment, git_
- **R1017** — broadcast event received AND UI instance is detached (null) → terminates early without attempting UI update when UI is null — prevents NPE  _provisional · code, git_
- **R1019** — user data change broadcast received when UI instance is null → terminates cleanly without attempting grid refresh — input that would crash now returns early  _provisional · code, git_
- **R1023** — broadcast event received but UI instance is null (detached or not yet attached) → returns early without attempting UI update — prevents null-pointer crash  _provisional · code, git_
- **R1025** — user clicks on Accordion tab at index 1 (Electronics category) → ui.push_update — ComboBox value updates to 'Electronics' when Accordion tab is clicked (synchronization between components)  _provisional · code, git_
- **R1026** — user with ADMIN role clicks edit category button → ui.push_update — opens dialog window with caption 'Edit Category' for editing category  _provisional · code, git_
- **R1465** — user selects 'Garden' category from ComboBox → ui.push_update — selecting 'Garden' in ComboBox updates Accordion to display 'Garden' tab as selected  _provisional · code_
- **R1015** — cache refresh completes → ui.push_update — sends real-time data change notification to connected clients for products, categories, and users  _provisional · code, git_
- **R1020** — CategoryView is attached to the UI → ui.push_update — registers view to receive real-time data change broadcasts  _provisional · code, git_
- **R1024** — user with admin role is authenticated and view is in edit mode → ui.push_update — edit button remains hidden when another admin user logs in during an active edit session (UI state preservation during concurrent login changes)  _provisional · code, git_
- **R1027** — category is edited and saved → ui.push_update — edited category remains selected in both ComboBox and Accordion after update  _provisional · code, git_
- **R1028** — user toggles data source in CategoryView → ui.push_update — CategoryView switches between mock data (3 categories) and database data (2 categories) when button is clicked  _provisional · code, git_
- **R1029** — data set is toggled from MOCK to DATABASE and back to MOCK → ui.push_update — the view remembers and returns the MOCK data set state after toggling back (the test verifies the view's state-tracking contract)  _provisional · code, git_
- **R1466** — HelloView is rendered → ui.push_update — the view presents a DateField with date format 'yyyy-MM-dd' (testable contract)  _provisional · code_
- **R1459** — About view is displayed → ui.push_update — the newest Message is always displayed in the About view  _provisional · comment_
- **R1460** — Vaadin @Push enabled and UI event arrives on WebSocket thread → ui.push_update — bridges Spring Security thread-local context with Vaadin session-scoped storage so push threads carry authentication  _provisional · comment_
- **R1461** — authentication changes while using @Push (WebSocket threads) → ui.push_update — bridges Spring Security thread-local context with Vaadin session-scoped storage so authentication is available on push threads that lack HTTP session context  _provisional · comment_
- **R1462** — view detaches → ui.push_update — views must unregister on detach to avoid memory leaks (documented contract)  _provisional · comment_

### Implementation

- **R989** — test setup for AboutView → user.authorize_role — view receives login change event with admin role  _provisional · code, git_
- **R1032** — user is logged in → ui.show_button — Add Category button is visible when user is authenticated  _provisional · code, git_
- **R1442** — view detaches from UI → broadcaster.register_listener — unregisters broadcast listener to stop receiving push events  _provisional · code, git_
- **R1443** — view detaches from UI → vaadin.broadcast_ui — cleans up Vaadin UI component lifecycle via super.detach()  _provisional · code, git_

#### interaction

##### dialog

- **R919** — user clicks Save button and validation passes → ui.dialog.log_save — logs category_dialog_save with mode (edit/add) and category name at INFO level  _provisional · code, git_
- **R918** — user clicks Save button → form.extract_values — calls validateAndBuild() to extract and validate category from form fields  _provisional · code, git_
- **R920** — dialog is detached and not completed and draftSaveCallback is set → draft.save — persists unsaved product form state when dialog closes prematurely  _provisional · code, git_
- **R921** — dialog is detached and not completed and draftSaveCallback is set → form.extract_values — builds Product draft from current form fields via buildDraftProduct()  _provisional · code, git_
- **R922** — dialog is detached and not completed and draftSaveCallback is set and draft is not null → logs draft autosave event with mode (edit vs add) and product name  _provisional · code, git_
- **R923** — dialog is detached and not completed and draftSaveCallback is set and draft is not null → invokes draftSaveCallback with the built draft Product  _provisional · code, git_
- **R924** — dialog is detached → vaadin.detach — calls parent detach() to complete Vaadin component lifecycle cleanup  _provisional · code, git_
- **R990** — showDraftRestoreDialog is invoked → vaadin.show_notification — creates and displays a modal, non-resizable, non-closable window titled 'Draft Found' with 400px width  _provisional · code, git_

##### form

- **R935** — Draft#getProductName() is called → form.extract_values — returns the productName field value from the draft entity  _corroborated · code, git_
- **R869** — broadcast event received and editor is open (adminsNoteField is visible) → form.extract_values — closes editor to prevent concurrent edit conflict  _provisional · code, comment, git_
- **R930** — save button clicked and validation passes → form.extract_values — invokes onSave callback with validated Product, logs save event with mode (edit/add) and productName, sets completed flag true, and closes dialog  _provisional · code, git_
- **R931** — save button is clicked and validation succeeds → form.extract_values — logs save action with mode (edit/add) and product name at INFO level  _provisional · code, git_
- **R933** — all validation passes → form.extract_values — collects selected categories from category select into a HashSet  _provisional · code, git_
- **R936** — caller invokes setCategories with non-null Set<Category> → form.extract_values — setter accepts categories collection from form input and assigns to Draft field  _provisional · code, git_
- **R938** — username field value changes → form.extract_values — trims whitespace from username before validation and persistence  _provisional · code, git_
- **R940** — user clears all product search filters → form.extract_values — resets all filter state variables to empty/null (nameFilter, priceMinFilter, priceMaxFilter, availabilityFilter, stockMinFilter, categoryFilter)  _provisional · code, git_
- **R941** — set of Category objects with some null entries or null names → form.extract_values — extracts category names from a set, filtering out null categories and null names, and joins them with comma-space separator  _provisional · code, git_
- **R942** — button click event fires → form.extract_values — extracts name from TextField and date from DateField on button click  _provisional · code, git_
- **R943** — button click event fires and name is null or empty/whitespace → defaults name value to 'Stranger' when input is null or whitespace-only  _provisional · code, git_
- **R944** — progress bar is created → vaadin.create_progress_indicator — instantiates ProgressBar component with caption 'Progress of filling required fields:' sized to full width  _provisional · code, git_
- **R945** — category name passes validation → form.extract_values — extracts trimmed category name from UI field and sets it on the category entity  _provisional · code, git_
- **R946** — building product from dialog fields → form.extract_values — reads user input from product name, price, stock count, availability, and category fields  _provisional · code, git_
- **R947** — creating new product → form.extract_values — creates new empty Product instance when not editing  _provisional · code, git_
- **R948** — caller provides a draft-save callback for a Product → form.extract_values — stores the callback reference for later invocation  _provisional · code, git_
- **R949** — product name field contains value → form.extract_values — trims whitespace from product name before validation  _provisional · code, git_
- **R950** — price field contains value → form.extract_values — trims whitespace from price field and parses as BigDecimal  _provisional · code, git_
- **R951** — stock count field contains value → form.extract_values — trims whitespace from stock count field and parses as integer  _provisional · code, git_
- **R952** — category name field is populated and Save button is clicked → form.extract_values — extracts category name from TextField  _provisional · code, git_
- **R953** — user modifies category name in the form → form.extract_values — modified category name value is extracted from the text field  _provisional · code, git_
- **R954** — user fills product form and selects categories → form.extract_values — reads user input from product form fields (name, price, stock, categories)  _provisional · code, git_
- **R1448** — Draft entity setPrice method is invoked → form.extract_values — updates the price field of the Draft entity with the provided BigDecimal value  _provisional · code_
- **R932** — all validation passes → form.extract_values — extracts and sets validated product name (trimmed), price, availability, stock count, and categories onto product entity  _provisional · code, git_
- **R934** — Draft productId field needs to be set internally → form.extract_values — setProductId(Long) assigns the productId field from caller-supplied value  _provisional · code, git_
- **R937** — entity collections are retrieved → creates immutable snapshots of Product, Category, and User collections via unmodifiableList wrapping  _provisional · code, git_
- **R939** — registration save button clicked or cancel button clicked → form.extract_values — resets registration form state (clears username field, hides validation label, disables save button, closes popup)  _provisional · code, git_
- **R955** — two text fields require user input to track progress → vaadin.bind_field — attaches value change listeners to both required text fields to track user input state  _provisional · code, git_
- **R956** — method is called to set up progress tracking → initializes progress bar state immediately by triggering the value change listener with null event  _provisional · code, git_
- **R957** — user clicks cancel button → form.populate_fields — resets registration form fields and closes popup  _provisional · code, git_
- **R959** — draft has null id (not isEdit branch) → form.populate_fields — opens AddProductDialog in create mode with draft product data  _provisional · code, git_
- **R962** — CategoryView initialization → form.populate_fields — initializes selectedCategory to the first category in the current data set, or null if empty  _provisional · code, git_
- **R963** — refreshView is called with category list and selection name → form.populate_fields — populates Accordion with provided category list  _provisional · code, git_
- **R964** — refreshView is called with category list and selection name → form.populate_fields — populates ComboBox with provided category list and selects the named category  _provisional · code, git_
- **R965** — HelloView left side is rendered → form.populate_fields — progress bar updates are handled based on required field state  _provisional · code, git_
- **R967** — constructor invoked with non-null existingCategory parameter → form.populate_fields — pre-fills category name field with existing category name (or empty string if name is null)  _provisional · code, git_
- **R968** — AddProductDialog is instantiated with categories and save callback, but no existing product → form.populate_fields — delegates to three-argument constructor, passing null for the product parameter (realises product creation mode)  _provisional · code, git_
- **R969** — existingProduct is not null → form.populate_fields — pre-fills productNameField with existingProduct.getProductName() or empty string if null  _provisional · code, git_
- **R970** — editingProduct field is null during pre-fill → form.populate_fields — provides default values when existing product fields are null (empty string for name, '0' for price/stock, COMING for availability)  _provisional · code, git_
- **R971** — editing existing product → form.populate_fields — creates new Product by copying editingProduct when in edit mode  _provisional · code, git_
- **R973** — user selects a category tab in the accordion → vaadin.navigate_view — switches active category context by clicking accordion tab (index 1 for Electronics)  _provisional · code, git_
- **R975** — HelloView DateField is initialized → form.populate_fields — DateField defaults to today's date (LocalDate.now())  _provisional · code, git_
- **R976** — entering draft data in add-product form → form.populate_fields — sets 'Cancelled Product' as product name value in text field  _provisional · code, git_
- **R1451** — AddCategoryDialog constructor invoked with onSave callback only → form.populate_fields — delegates to two-parameter constructor with null category (new category mode)  _provisional · code_
- **R958** — user registration persisted successfully → form.populate_fields — refreshes usernameSelect ComboBox items via loadAllUsernames and pre-selects new username  _provisional · code, git_
- **R960** — test data is needed for ProductView → form.populate_fields — constructs test product collection with three products (Book A, Gadget B, Book C) spanning two categories (Books, Electronics)  _provisional · code, git_
- **R961** — CategoryView is attached to the UI → form.populate_fields — initialises view components with retrieved data  _provisional · code, git_
- **R966** — broadcast event received and message exists → form.populate_fields — updates adminsNote caption with formatted timestamp and value with message text  _provisional · code, git_
- **R972** — product name field has value → form.populate_fields — sets product name to trimmed field value, or empty string if null  _provisional · code, git_
- **R974** — test setup phase → vaadin.render_grid — CategoryView is populated with database categories (Furniture id=10, Clothing id=20) via appDataCache  _provisional · code, git_
- **R977** — draft product retrieved from database → form.populate_fields — loads draft product values (name, price, availability, stock count) into product dialog fields  _provisional · code, git_
- **R1449** — ProductView is attached to the UI → form.populate_fields — initializes the view with restored data  _provisional · code_
- **R1450** — editor mode is closed → form.populate_fields — updates edit button visibility state  _provisional · code_

##### grid

- **R979** — ProductView initialisation → creates a details row generator that displays dummy product details when a grid row is clicked  _provisional · code, git_
- **R980** — ProductView initialisation → creates filter header row for grid to enable product filtering  _provisional · code, git_

##### layout

- **R983** — ProductView initialisation → arranges UI with horizontal split panel — 80% left (grid and buttons) and 20% right (pie chart)  _provisional · code, git_

##### user_events

- **R885** — Accordion tab changes → user.authorize_role — shows 'Edit Category' button only when a category is selected and user is admin  _provisional · code, git_
- **R886** — all required fields in HelloView are cleared → vaadin.bind_field — progress bar resets to 0.0 when all required fields are cleared  _provisional · code, git_
- **R887** — Add Product button clicked and user is logged in → opens AddProductDialog with available categories and callback to add product to current data set  _provisional · code, git_
- **R888** — cancel button clicked → logs cancel event and closes dialog without invoking onSave callback  _provisional · code, git_
- **R889** — clear filters button is clicked → vaadin.bind_field — resets name filter field value to empty string  _provisional · code, git_
- **R890** — clear filters button is clicked → vaadin.bind_field — resets price minimum filter field value to empty string  _provisional · code, git_
- **R891** — clear filters button is clicked → vaadin.bind_field — resets price maximum filter field value to empty string  _provisional · code, git_
- **R892** — clear filters button is clicked → vaadin.bind_field — resets stock minimum filter field value to empty string  _provisional · code, git_
- **R896** — button click in HelloView after validation → vaadin.render_grid — adds label component to UI displaying default value 'Stranger'  _provisional · code, git_
- **R894** — button click in HelloView without filling required fields → vaadin.validate_binder — triggers validation on button click  _provisional · code, git_
- **R897** — user is logged in and clicks 'Add Category' → vaadin.navigate_view — opens AddCategoryDialog for creating new category  _provisional · code, git_
- **R898** — user is not logged in and clicks 'Add Category' → vaadin.show_notification — displays warning message that login is required  _provisional · code, git_
- **R899** — add-category button is clicked → vaadin.show_notification — opens add-category dialog (Window component)  _provisional · code, git_
- **R900** — Add Category button clicked on mock dataset → vaadin.show_notification — opens Add Category dialog window when button is clicked  _provisional · code, git_
- **R901** — user clicks 'Edit Category' button and a category is selected → vaadin.navigate_view — opens AddCategoryDialog for editing the selected category  _provisional · code, git_
- **R902** — user clicks edit button on a category → form.populate_fields — loads the current category name into the name field for editing  _provisional · code, git_
- **R903** — user clicks 'Switch data set' button while using mock data → jpa.query_repository — loads categories from database via appDataCache.getCategories()  _provisional · code, git_
- **R904** — user clicks 'Switch data set' button while using database data → session.store_attribute — switches to mock data set and stores data set preference  _provisional · code, git_
- **R905** — Edit Product button clicked → opens AddProductDialog populated with selected product data and callback to update product in current data set  _provisional · code, git_
- **R906** — save button clicked and validateAndBuild returns non-null category → invokes onSave callback with validated category, logs save event with mode and category name, then closes dialog  _provisional · code, git_
- **R907** — Save button is clicked in Add Category dialog with DATABASE dataset active → product.update — category is persisted via productDataService.updateCategory  _provisional · code, git_
- **R908** — Switch data set button clicked and current data set is MOCK → product.list — loads products from database cache and displays them in grid  _provisional · code, git_
- **R909** — Switch data set button clicked and current data set is DATABASE → product.list — loads mock products and displays them in grid  _provisional · code, git_
- **R910** — Switch data set button clicked → user.authorize_role — updates Add Product button visibility based on login state after data set switch  _provisional · code, git_
- **R913** — checkbox is checked then unchecked → vaadin.bind_field — checkbox state change triggers visibility toggle of detail labels  _provisional · code, git_
- **R915** — ComboBox value changes to null → vaadin.bind_field — clears selectedCategory and hides 'Edit Category' button when ComboBox selection is cleared  _provisional · code, git_
- **R916** — ComboBox value changes to a category name → vaadin.bind_field — updates Accordion to show the corresponding tab and updates selectedCategory  _provisional · code, git_
- **R925** — required field in HelloView changes from filled to empty → vaadin.bind_field — progress bar value decrements when a required field is cleared (drops by 0.5 per field cleared)  _provisional · code, git_
- **R927** — both required fields are filled (non-null and non-empty after trimming) → sets progress bar value to 1.0 (full completion) when both fields contain non-empty text  _provisional · code, git_
- **R928** — exactly one required field is filled (non-null and non-empty after trimming) → sets progress bar value to 0.5 (half completion) when only one field contains non-empty text  _provisional · code, git_
- **R929** — neither required field is filled (both null or empty/whitespace-only) → sets progress bar value to 0.0 (no completion) when both fields are empty  _provisional · code, git_
- **R926** — text field value changes → form.extract_values — reads current values from both required text fields on every change event  _provisional · code, git_
- **R981** — grid item click → toggles details visibility for clicked product — closes previously open details if different product is clicked  _provisional · code, git_
- **R984** — user clicks navigation button with id 'nav-about' → vaadin.navigate_view — transitions MainView to display AboutView in subview-content container  _provisional · code, git_
- **R985** — user clicks navigation button with id 'nav-categories' → vaadin.navigate_view — transitions MainView to display CategoryView in subview-content container  _provisional · code, git_
- **R986** — user clicks navigation button with id 'nav-hello' → vaadin.navigate_view — transitions MainView to display HelloView in subview-content container  _provisional · code, git_
- **R987** — user clicks navigation button with id 'nav-products' → vaadin.navigate_view — transitions MainView to display ProductView in subview-content container  _provisional · code, git_
- **R992** — text area is not visible (editor not opened) and blur event occurs → vaadin.validate_binder — blur is a no-op when editor not opened (does not call messageService.updateMessage)  _provisional · code, git_
- **R993** — user with ADMIN role blurs text area after editing message → vaadin.bind_field — text area value is bound to message update flow  _provisional · code, git_
- **R1453** — admin user blurs text area after editing message → vaadin.navigate_view — closes editor UI (hides text area, shows label) after save completes  _provisional · code_
- **R1454** — admin user blurs text area after editing message → vaadin.bind_field — updates label display with saved message content after blur  _provisional · code_
- **R998** — user with USER role is logged in → vaadin.navigate_view — clicking add-category button opens a dialog (Window component)  _provisional · code, git_
- **R999** — add-category dialog is open → vaadin.navigate_view — clicking cancel button (id: add-category-cancel) closes the dialog  _provisional · code, git_
- **R1038** — user moves focus away from admin note editor → vaadin.bind_field — blur listener triggers save and close of editor  _provisional · code, git_
- **R1039** — cancel button clicked in add product dialog → verifies productDataService.saveDraft is never called with any arguments  _provisional · code, git_
- **R1468** — user clicks accordion tab at index 2 → vaadin.bind_field — clicking accordion tab 2 ('Garden') updates the bound ComboBox to display 'Garden'  _provisional · code_
- **R1040** — user clicks switch data set button → vaadin.bind_field — simulates button click via test API to verify UI interaction  _provisional · code, git_
- **R1042** — user clicks Discard button → closes dialog, logs draft_discard event with userId, and calls productDataService.saveDraft(user, null) to clear the draft  _provisional · code, git_
- **R1043** — user is admin and draft exists and user clicks discard button → draft.save — persists null product for user (deletes draft)  _provisional · code, git_
- **R1044** — user clicks edit button → vaadin.bind_field — shows editor text area, hides display label and edit button, populates editor with current note value, and sets focus  _provisional · code, git_
- **R1045** — after grid item click → grid item details become visible for the clicked item  _provisional · code, git_
- **R1049** — grid item details are hidden → vaadin.render_grid — first click on a grid row opens details for that item  _provisional · code, git_
- **R1050** — grid item details are visible → vaadin.render_grid — second click on the same grid row closes details for that item  _provisional · code, git_
- **R1048** — user clicks on a grid row → vaadin.render_grid — clicking a grid row toggles details visibility for that item  _provisional · code, git_
- **R1051** — user clicks Restore button → closes dialog, logs draft_restore event with userId, and invokes openDialogFromDraft(user, draftProduct)  _provisional · code, git_
- **R1052** — user clicks switch data set button → vaadin.navigate_view — switches to DATABASE dataset  _provisional · code, git_
- **R1053** — user clicks tab at index 1 in TabSheet → vaadin.navigate_view — clicking tab 1 switches the selected tab in the TabSheet  _provisional · code, git_
- **R1469** — user clicks third tab (index 2) in TabSheet → vaadin.navigate_view — switches TabSheet selected tab to Tab 3  _provisional · code_
- **R1055** — user detaches from ProductView without explicit save or cancel action → jpa.persist_entity — saves draft Product entity via productDataService  _provisional · code, git_
- **R1470** — ComboBox item 'Electronics' is clicked → vaadin.navigate_view — switching ComboBox selection changes Accordion selected tab to corresponding section  _provisional · code_
- **R1471** — ComboBox item 'Books' is clicked after 'Electronics' → vaadin.navigate_view — switching back to previous ComboBox selection updates Accordion tab correctly (round-trip navigation)  _provisional · code_
- **R1057** — user checks 'Show details' checkbox → vaadin.bind_field — checkbox value change listener toggles visibility of detail labels in all three tabs  _provisional · code, git_

#### vaadin_framework

- **R1473** — ProductView chart configuration access → vaadin.access_chart_config — test reads chart configuration and title text  _provisional · code_
- **R1058** — HelloView is attached to the UI → logs 'attached' message at INFO level  _provisional · code, git_
- **R1059** — on every Vaadin request (including WebSocket push messages) → vaadin.access_ui_thread — restores Spring Security context from VaadinSession to thread-local SecurityContextHolder  _provisional · code, git_
- **R1062** — broadcast event received AND UI instance is detached (null) → vaadin.access_ui_thread — attempts to obtain UI instance; returns early when UI is null (no operation performed)  _provisional · code, git_
- **R1063** — broadcast event received AND UI instance exists → vaadin.access_ui_thread — executes category refresh code in UI lock context via ui.access()  _provisional · code, git_
- **R1064** — Category entity data changes → vaadin.access_ui_thread — delegates to CategoryView.onCategoryDataChanged() in UI thread context when notified  _provisional · code, git_
- **R1065** — view attached to UI → vaadin.access_ui_thread — initializes view components via init() in UI attach lifecycle  _provisional · code, git_
- **R1066** — broadcast event received → vaadin.access_ui_thread — executes refresh logic within UI lock context  _provisional · code, git_
- **R1474** — HelloView is attached to the UI → vaadin.access_ui_thread — invokes parent attach() lifecycle method  _provisional · code_
- **R1476** — CategoryView needs to determine user authentication state → vaadin.access_ui_thread — delegates to parent AppUI to retrieve logged-in status  _provisional · code_
- **R1478** — test environment without real VaadinSession → vaadin.access_ui_thread — exercises fallback paths using SecurityContextHolder directly (VaadinSession-based paths covered by UI tests with mocked environment)  _provisional · comment_
- **R1060** — CategoryView detaches from UI → vaadin.access_ui_thread — invokes parent detach to complete Vaadin component lifecycle cleanup  _provisional · code, git_
- **R1061** — CategoryView is attached to the UI → vaadin.access_ui_thread — executes attach lifecycle in UI thread context  _provisional · code, git_
- **R1067** — test setup for HelloView UI tests → vaadin.access_ui_thread — mocks Vaadin UI context for test execution  _provisional · code, git_
- **R1475** — ProductView needs to remember the active DataSet → vaadin.access_ui_thread — delegates DataSet storage to AppUI by casting getUI() and calling setActiveDataSet  _provisional · code_
- **R1477** — CategoryView remembers which DataSet the user selected → vaadin.access_ui_thread — delegates to the AppUI instance to record the DataSet (realises the toggle-persistence contract)  _provisional · code_
- **R1479** — VaadinSession is not available → vaadin.access_ui_thread — uses SecurityContextHolder fallback path directly (VaadinSession-based paths tested elsewhere)  _provisional · comment_
- **R873** — ProductView filter row initialization → vaadin.bind_field — stock minimum filter field is present in the filter row  _corroborated · code, comment, git_
- **R1068** — login UI initialization → vaadin.bind_field — creates and configures user label with ID 'nav-user' displaying current user text  _provisional · code, git_
- **R1069** — login UI initialization → vaadin.bind_field — creates login popup with ID 'nav-login-popup' configured to not hide on mouse out  _provisional · code, git_
- **R1070** — login UI initialization → vaadin.bind_field — creates login toggle button with ID 'nav-login'  _provisional · code, git_
- **R1071** — login UI initialization → vaadin.bind_field — creates register popup with ID 'nav-register-popup' configured to not hide on mouse out  _provisional · code, git_
- **R1072** — login UI initialization → vaadin.bind_field — creates register button with label 'Register' and ID 'nav-register'  _provisional · code, git_
- **R1073** — dialog initialisation → vaadin.bind_field — creates form fields for product name (max length constraint), price (€), availability (ComboBox with all Availability enum values, default COMING), stock count (default '0'), and categories (TwinColSelect with available categories)  _provisional · code, git_
- **R1074** — constructor is invoked → vaadin.bind_field — sets availability combo default value to COMING and disallows empty selection  _provisional · code, git_
- **R1075** — dialog initialisation → vaadin.bind_field — configures dialog as modal, non-resizable, 500px wide, centered, with FormLayout having margin enabled  _provisional · code, git_
- **R1076** — dialog initialisation → vaadin.bind_field — assigns element IDs 'add-product-save' and 'add-product-cancel' to save and cancel buttons respectively  _provisional · code, git_
- **R1077** — user has ADMIN role and selects a product in the grid and clicks edit button → vaadin.bind_field — product name field is populated with selected product's name value  _provisional · code, git_
- **R1078** — user has ADMIN role and selects a product in the grid and clicks edit button → vaadin.bind_field — availability combobox is populated with selected product's availability value  _provisional · code, git_
- **R1079** — user has ADMIN role and selects a product in the grid and clicks edit button → vaadin.bind_field — stock count field is populated with selected product's stock count value  _provisional · code, git_
- **R1081** — MainView is initialized → applies custom background style (CUSTOM_BG) to allow white borderless fields  _provisional · code, git_
- **R1082** — user is logged in → vaadin.bind_field — sets login toggle caption to 'Logout'  _provisional · code, git_
- **R1083** — user is logged in → vaadin.bind_field — hides register button from view  _provisional · code, git_
- **R1084** — user is not logged in → vaadin.bind_field — sets login toggle caption to 'Login'  _provisional · code, git_
- **R1085** — user is not logged in → vaadin.bind_field — shows register button in view  _provisional · code, git_
- **R1087** — building product from dialog fields → vaadin.bind_field — binds category select to Product.categories as a Set  _provisional · code, git_
- **R1088** — HelloView is rendered in the UI → vaadin.bind_field — TextField with caption 'Type your name here:' is present in the view  _provisional · code, git_
- **R1089** — HelloView is rendered in the UI → vaadin.bind_field — DateField with caption 'Select a date:' is present in the view  _provisional · code, git_
- **R1093** — login popup is opened → vaadin.bind_field — username combo box allows empty selection and displays placeholder text 'Select user'  _provisional · code, git_
- **R1094** — cancel button clicked → vaadin.bind_field — resets username selection to null and closes popup  _provisional · code, git_
- **R1095** — product name filter field is created → vaadin.bind_field — creates a text field for case-insensitive substring filtering of product names  _provisional · code, git_
- **R1096** — price minimum filter field is created → vaadin.bind_field — creates a text field for minimum price threshold filtering  _provisional · code, git_
- **R1097** — price maximum filter field is created → vaadin.bind_field — creates a text field for maximum price threshold filtering  _provisional · code, git_
- **R1098** — availability filter combo box is created → vaadin.bind_field — creates a combo box populated with all Availability enum values, allowing empty selection  _provisional · code, git_
- **R1099** — stock minimum filter field is created → vaadin.bind_field — creates a text field for minimum stock threshold filtering  _provisional · code, git_
- **R1100** — category filter combo box is created → vaadin.bind_field — creates a combo box for category filtering, populated via refreshCategoryComboBox(), with Category name as caption and empty selection allowed  _provisional · code, git_
- **R1101** — ProductView initialisation → vaadin.bind_field — configures grid columns with captions, IDs, widths, and style generators for alignment  _provisional · code, git_
- **R1102** — ProductView requests registered entity types → vaadin.bind_field — returns a list containing EntityType.CATEGORY and EntityType.PRODUCT as the registered types  _provisional · code, git_
- **R1103** — UserManagementView is instantiated → disables margin on the layout component (setMargin(false))  _provisional · code, git_
- **R1104** — user attempts to change their own role → vaadin.bind_field — disables role combo box when isCurrentUser(user) is true  _provisional · code, git_
- **R1105** — role combo box is created → vaadin.bind_field — populates combo box with USER and ADMIN roles, disallows empty selection, sets current user role as value, and sets width to 120px  _provisional · code, git_
- **R1106** — CategoryView is attached to the UI → vaadin.bind_field — sets edit-category button to hidden state on attach  _provisional · code, git_
- **R1107** — CategoryView initialization → vaadin.bind_field — synchronizes ComboBox selection with Accordion tab selection bidirectionally  _provisional · code, git_
- **R1108** — HelloView constructor is invoked → vaadin.bind_field — sets margin to false (mainView already has margin)  _provisional · code, git_
- **R1109** — HelloView left side is rendered → vaadin.bind_field — two required text fields are bound to Binder instances for validation  _provisional · code, git_
- **R1110** — AboutView constructor is invoked → vaadin.bind_field — retrieves MessageService from AppDataCache and stores it in instance field  _provisional · code, git_
- **R1111** — message exists in service → vaadin.bind_field — populates adminsNote caption with formatted timestamp and value with message content  _provisional · code, git_
- **R1112** — no message exists in service → vaadin.bind_field — displays NO_MESSAGE_TEXT placeholder when no message is available  _provisional · code, git_
- **R1113** — dialog construction → vaadin.bind_field — configures category name text field with max length constraint (CATEGORY_NAME_MAX_LENGTH), full width, required indicator visible  _provisional · code, git_
- **R1114** — building product from dialog fields with valid price → vaadin.bind_field — parses price field string to BigDecimal and binds to Product.price  _provisional · code, git_
- **R1115** — building product from dialog fields with valid stock count → vaadin.bind_field — parses stock count field string to Integer and binds to Product.stockCount  _provisional · code, git_
- **R1117** — MainViewTest needs CategoryView dependency → vaadin.bind_field — test overrides createCategoryView to inject MockCategoryView with appDataCache  _provisional · code, git_
- **R1118** — test setup for MainView UI unit tests → vaadin.bind_field — mocks Vaadin UI context (UI, content attachment) for browserless testing  _provisional · code, git_
- **R1119** — admin's note label is present → vaadin.bind_field — admin's note label uses HTML content mode (not plain text or preformatted)  _provisional · code, git_
- **R1120** — AboutView CheckBox is initially rendered → vaadin.bind_field — 'Show details' checkbox is unchecked by default (initial state is false)  _provisional · code, git_
- **R1122** — checkbox with caption 'Show details' is checked → vaadin.bind_field — locates checkbox by caption 'Show details' and sets its value to true  _provisional · code, git_
- **R1123** — checking the 'Show details' checkbox → vaadin.render_grid — details component (second component in each tab's VerticalLayout) becomes visible in all three tabs simultaneously  _provisional · code, git_
- **R1124** — user has ADMIN role and clicks edit button → vaadin.bind_field — text area is pre-filled with existing note content when edit mode is activated  _provisional · code, git_
- **R1125** — LoginChangeEvent with isLoggedIn=false → vaadin.bind_field — AboutView hides admin-edit button on logout event  _provisional · code, git_
- **R1126** — test setup for AboutView → vaadin.bind_field — instantiates MockAboutView with appDataCache and sets it as UI content  _provisional · code, git_
- **R1129** — test setup for AboutView UI tests → vaadin.bind_field — mocks Vaadin UI instance for testing  _provisional · code, git_
- **R1131** — test execution for CategoryView → vaadin.bind_field — test verifies accordion tab captions match expected category names  _provisional · code, git_
- **R1132** — user enters category name in dialog field → vaadin.bind_field — binds TextField to category name property  _provisional · code, git_
- **R1133** — Add Category dialog is open → vaadin.bind_field — Category Name text field is present and accepts input  _provisional · code, git_
- **R1134** — CategoryView ComboBox is initialized → vaadin.bind_field — ComboBox default value is set to 'Books'  _provisional · code, git_
- **R1135** — CategoryView is instantiated in test → vaadin.bind_field — CategoryView has no margin (margin.hasAll() returns false)  _provisional · code, git_
- **R1136** — CategoryView UI contains an edit-category button → vaadin.bind_field — button with id 'edit-category-btn' exists in the UI  _provisional · code, git_
- **R1137** — edit-category button is rendered → vaadin.bind_field — button displays caption 'Edit Category'  _provisional · code, git_
- **R1139** — CategoryView UI initialisation → vaadin.bind_field — edit category button is initially hidden (not visible on component creation)  _provisional · code, git_
- **R1140** — user has ADMIN role and selects a different accordion tab before editing → vaadin.bind_field — pre-fills the category name field with the selected tab's category name when edit dialog opens  _provisional · code, git_
- **R1141** — user has ADMIN role and edit button is clicked with default 'Books' category selected → vaadin.bind_field — category name field is populated with selected category value ('Books')  _provisional · code, git_
- **R1144** — edit button is clicked for selected category → vaadin.bind_field — populates category name field with existing category data for editing  _provisional · code, git_
- **R1146** — user clicks 'Switch data set' button → vaadin.bind_field — button click triggers data source toggle from mock to database categories  _provisional · code, git_
- **R1147** — CategoryView UI is rendered with a switch data button → vaadin.bind_field — button with caption 'Switch data set' is bound to toggle data source  _provisional · code, git_
- **R1150** — HelloView is instantiated and set as UI content → vaadin.bind_field — DateField component with caption 'Select a date:' is present in the view  _provisional · code, git_
- **R1151** — HelloView instance is created and set as UI content → vaadin.bind_field — HelloView has no margin (margin disabled on the view component)  _provisional · code, git_
- **R1154** — HelloView is rendered and one required field is filled → vaadin.bind_field — progress bar value is bound to form completion state (0.5 when one of two required fields filled)  _provisional · code, git_
- **R1155** — locating styled required field in test → vaadin.bind_field — TextField with caption 'Styled required field' is located by selector  _provisional · code, git_
- **R1157** — HelloView contains two required text fields (styled and normal) and a progress bar → vaadin.bind_field — progress bar value tracks completion ratio of required fields (0.0 when none filled, 0.5 when one filled, 1.0 when both filled)  _provisional · code, git_
- **R1159** — test needs to locate the availability filter UI component → vaadin.bind_field — locates ComboBox<Availability> by id 'filter-availability' using TestBench selector  _provisional · code, git_
- **R1161** — availability filter set to DISCONTINUED → vaadin.bind_field — availability filter binds to Availability.DISCONTINUED value  _provisional · code, git_
- **R1162** — test needs to locate the category filter ComboBox component → vaadin.bind_field — locates ComboBox<Category> by id 'filter-category' for test interaction  _provisional · code, git_
- **R1163** — clear filters button is clicked → vaadin.bind_field — filter fields (name, availability) are reset to empty/null values  _provisional · code, git_
- **R1170** — ProductViewFilterTest verifies ProductView filtering UI → vaadin.bind_field — name filter field exists in ProductView UI  _provisional · code, git_
- **R1172** — ProductView filter UI test suite → vaadin.bind_field — price minimum filter field exists in the UI (test verifies field presence)  _provisional · code, git_
- **R1174** — test needs to locate the price max filter field → vaadin.bind_field — locates TextField component by id 'filter-price-max'  _provisional · code, git_
- **R1176** — test needs to locate the price minimum filter field in ProductView UI → vaadin.bind_field — locates TextField component by DOM id 'filter-price-min' for test interaction  _provisional · code, git_
- **R1179** — ProductView add-product dialog is opened when database data set is active → vaadin.bind_field — category dropdown in add-product dialog is populated from appDataCache.getCategories() rather than hitting the service directly  _provisional · code, git_
- **R1180** — test execution for draft auto-save verification → vaadin.bind_field — populates Product Name field with 'Saved Product' and Stock Count field with '10'  _provisional · code, git_
- **R1183** — ProductView UI test initialization → vaadin.bind_field — edit product button is initially hidden (button with id 'edit-product-btn' has isVisible() = false)  _provisional · code, git_
- **R1186** — user has ADMIN role and selects a product in the grid and clicks edit button → vaadin.bind_field — price field is populated with selected product's price value  _provisional · code, git_
- **R1188** — test setUp for ProductView UI test → vaadin.bind_field — mocks Vaadin UI infrastructure (mockVaadin) for testing ProductView  _provisional · code, git_
- **R1192** — test setup for UserManagementView → vaadin.bind_field — initialises mock UI container and mounts view as content  _provisional · code, git_
- **R1480** — editor mode is closed → vaadin.bind_field — makes admin note label visible  _provisional · code_
- **R1481** — editor mode is closed → vaadin.bind_field — hides admin note edit field  _provisional · code_
- **R1482** — ProductView UI is rendered → vaadin.bind_field — Add Product button exists with DOM id 'add-product-btn'  _provisional · code_
- **R1483** — ProductView UI is rendered → vaadin.bind_field — Add Product button displays caption 'Add Product'  _provisional · code_
- **R1484** — categories list provided to populate combo box → vaadin.bind_field — extracts category names from category list and binds them to combo box items  _provisional · code_
- **R1485** — selectName is non-null and exists in the category names list → vaadin.bind_field — sets combo box value to the specified selectName  _provisional · code_
- **R1486** — selectName is null or does not exist in the category names list, and names list is non-empty → vaadin.bind_field — sets combo box value to the first category name as default  _provisional · code_
- **R1489** — test needs to remove focus from a text area component → vaadin.bind_field — removes focus from text area by creating a dummy button, adding it to the view, and focusing it  _provisional · code_
- **R1491** — CategoryView UI interaction test → vaadin.bind_field — ComboBox with caption 'Open section' is bound to category selection  _provisional · code_
- **R1492** — user selects Electronics category in category filter → vaadin.bind_field — category filter UI field is bound to Category value  _provisional · code_
- **R1493** — delete button clicked for a user → vaadin.bind_field — obtains delete button via column's ValueProvider applied to user  _provisional · code_
- **R1080** — MainView is initialized → vaadin.bind_field — inherits VerticalLayout defaults (margin and spacing enabled, full width)  _provisional · code, git_
- **R1086** — constructor is invoked → vaadin.bind_field — configures category select as twin-column component with available categories and category name display  _provisional · code, git_
- **R1090** — ProductView UI test setup → vaadin.bind_field — locates 'Switch data set' button by caption in test  _provisional · code, git_
- **R1091** — ProductView UI test setup → verifies button existence (assertNotNull on switch button)  _provisional · code, git_
- **R1092** — AppUI is instantiated → vaadin.bind_field — initialises Vaadin UI component hierarchy by calling super() and storing MainView reference  _provisional · code, git_
- **R1116** — test setup requires ProductView instance → vaadin.bind_field — returns a mock ProductView backed by appDataCache for test isolation  _provisional · code, git_
- **R1127** — AboutView has an existing admin message → vaadin.bind_field — displays the admin message text in a Label component with id 'admins-note'  _provisional · code, git_
- **R1128** — LoginChangeEvent with Role.ADMIN received → vaadin.bind_field — AboutView updates UI state based on login change event with admin role  _provisional · code, git_
- **R1130** — AboutView contains a TextArea with id 'admins-text-area' → vaadin.bind_field — TextArea max length is bound to AboutView.MAX_MESSAGE_LENGTH constant  _provisional · code, git_
- **R1138** — CategoryView component instantiated in test context → vaadin.bind_field — CategoryView implements LoginChangeListener interface (component subscribes to login state changes)  _provisional · code, git_
- **R1142** — user clicks switch data set button → vaadin.bind_field — CategoryView remembers which data set (DATABASE vs other) was selected via button interaction  _provisional · code, git_
- **R1143** — CategoryView is in edit mode for existing category → vaadin.bind_field — edit button with id 'edit-category-btn' is visible and clickable when user has appropriate permissions  _provisional · code, git_
- **R1145** — test setup for CategoryView UI tests → vaadin.bind_field — initializes mock Vaadin UI context with mocked ProductDataService and AppDataCache  _provisional · code, git_
- **R1148** — user clicks 'Switch data set' button in CategoryView → vaadin.bind_field — UI interaction triggers data-set switch to DATABASE  _provisional · code, git_
- **R1149** — test setup → vaadin.bind_field — locates TextField by caption 'Type your name here:' and Button by caption 'Add a line of text below'  _provisional · code, git_
- **R1152** — HelloView contains a TextField captioned 'Normal required field' → vaadin.bind_field — the TextField has placeholder text 'Just type something.'  _provisional · code, git_
- **R1153** — test setup for HelloView → vaadin.bind_field — locates TextField components by caption ('Styled required field', 'Normal required field')  _provisional · code, git_
- **R1156** — HelloView test setup → vaadin.bind_field — locates TextField by caption 'Normal required field' and sets its value  _provisional · code, git_
- **R1158** — HelloView is rendered with required fields → vaadin.bind_field — two TextField components are present in the view: 'Styled required field' and 'Normal required field'  _provisional · code, git_
- **R1160** — category filter is queried → vaadin.bind_field — category filter field is bound to Category value (Books category can be set as filter value)  _provisional · code, git_
- **R1164** — test needs to locate the clear-filters button in ProductView → vaadin.bind_field — locates UI Button component by id 'clear-filters-btn'  _provisional · code, git_
- **R1165** — all six filters active with values targeting Book A exclusively → vaadin.bind_field — UI filter fields bound to filtering logic that evaluates conjunction of all active constraints  _provisional · code, git_
- **R1166** — product name filter receives value → vaadin.bind_field — binds name filter field to filtering logic  _provisional · code, git_
- **R1167** — minimum price filter receives value → vaadin.bind_field — binds price minimum filter field to filtering logic  _provisional · code, git_
- **R1168** — ProductViewFilterTest test execution → vaadin.bind_field — category filter accepts Category object (Electronics) as setValue parameter  _provisional · code, git_
- **R1169** — ProductViewFilterTest test execution → vaadin.bind_field — stock minimum filter accepts String value ('1') as setValue parameter  _provisional · code, git_
- **R1171** — ProductView filtering UI is rendered → vaadin.bind_field — price max filter field exists in the UI component tree  _provisional · code, git_
- **R1173** — test needs to locate the name filter field in ProductView → vaadin.bind_field — locates TextField component by id 'filter-name' for test interaction  _provisional · code, git_
- **R1175** — nameFilter().setValue("gadget") called → vaadin.bind_field — UI name filter field is bound and filters grid data source  _provisional · code, git_
- **R1177** — test setup for ProductViewFilterTest → vaadin.bind_field — initialises mock Vaadin UI with test content  _provisional · code, git_
- **R1178** — test needs to interact with the stock minimum filter field in ProductView → vaadin.bind_field — locates the stock minimum filter TextField by its element ID 'filter-stock-min'  _provisional · code, git_
- **R1181** — add product dialog is open → vaadin.bind_field — populates Product Name text field with test value 'Mock Draft'  _provisional · code, git_
- **R1182** — ProductView is initialized → vaadin.bind_field — connects Product Name text field to product data model  _provisional · code, git_
- **R1184** — user has ADMIN role and product name field is modified → vaadin.bind_field — binds product name text field to allow value changes  _provisional · code, git_
- **R1185** — user has ADMIN role AND a product is selected in the grid → vaadin.bind_field — sets selected value on grid's single-select model  _provisional · code, git_
- **R1187** — ProductView component instantiation → vaadin.bind_field — ProductView implements LoginChangeListener interface to receive login state changes  _provisional · code, git_
- **R1190** — user role change interaction on non-current user → vaadin.bind_field — ComboBox for user role is created via the column's ValueProvider and bound to the user model  _provisional · code, git_
- **R1191** — UserManagementView component is instantiated → vaadin.bind_field — UserManagementView implements LoginChangeListener interface (realises real-time login state propagation)  _provisional · code, git_
- **R1488** — MainViewTest requires a UserManagementView instance for testing → vaadin.bind_field — provides a mock UserManagementView implementation that uses appDataCache instead of real dependencies  _provisional · code_
- **R1490** — TabSheet first tab is selected → vaadin.bind_field — selected tab caption is 'Tab 1'  _provisional · code_
- **R1487** — AddCategoryDialog displays → vaadin.bind_field — provides field for category name with input validation  _provisional · comment_
- **R1189** — ProductView switch button state at test start → button may be disabled initially while async data load completes (test environment timing uncertainty)  _provisional · code, git_
- **R1495** — view is attached to UI → vaadin.broadcast_ui — registers component as broadcast listener to receive real-time updates  _provisional · code_
- **R1494** — active UI instances → vaadin.broadcast_ui — typically one listener per active UI  _provisional · comment_
- **R1193** — CategoryView constructor is invoked → vaadin.configure_layout — disables margin on the layout (setMargin(false))  _provisional · code, git_
- **R1496** — HorizontalSplitPanel in ProductView is configured → split panel has split position of 80%  _provisional · code_
- **R1194** — action button is created → vaadin.create_button — instantiates Button with label 'Add a line of text below' positioned below input fields  _provisional · code, git_
- **R1195** — ProductView detaches from UI → broadcaster.register_listener — unregisters broadcastListener from AppDataBroadcaster (cleanup step in detach lifecycle)  _provisional · code, git_
- **R1497** — UserManagementView detaches from UI → broadcaster.register_listener — unregisters broadcast listener when view detaches  _provisional · code_
- **R1196** — ProductView detaches from UI → vaadin.navigate_view — invokes parent detach lifecycle (completes component detachment)  _provisional · code, git_
- **R1498** — UserManagementView detaches from UI → vaadin.access_ui_thread — cleans up Vaadin component lifecycle by calling super.detach()  _provisional · code_
- **R1499** — user is admin AND admins note is visible → vaadin.enable_component — makes edit button visible  _provisional · code_
- **R1197** — username validation succeeds → vaadin.enable_push — enables save button when validation passes  _provisional · code, git_
- **R1198** — user logs in with USER role in ProductView → vaadin.enable_push — add-product button becomes visible after LoginChangeEvent with authenticated user  _provisional · code, git_
- **R1500** — test needs MainView instance → vaadin.inject_dependency — constructs MainView with appDataCache injected for testing  _provisional · code_
- **R874** — test setup requires AboutView instance → vaadin.navigate_view — provides mock AboutView implementation for browserless UI unit tests  _provisional · code, comment, git_
- **R1199** — user clicks admin edit button while logged in as admin → vaadin.navigate_view — clicking the admin edit button transitions the AboutView to editing mode  _provisional · code, git_
- **R1200** — user role is ADMIN → vaadin.navigate_view — onLoginChange event with ADMIN role triggers UI update to show admin-edit button  _provisional · code, git_
- **R1205** — user login state changes to logged-in → vaadin.navigate_view — shows Add Product button when user logs in  _provisional · code, git_
- **R1206** — UI initialisation completes → vaadin.navigate_view — sets mainView as the UI content  _provisional · code, git_
- **R1207** — MainView attaches to UI → vaadin.navigate_view — removes all components then reinitializes the view  _provisional · code, git_
- **R1208** — MainView needs to instantiate CategoryView → vaadin.navigate_view — instantiates CategoryView with appDataCache dependency  _provisional · code, git_
- **R1209** — MainView constructs AboutView component → vaadin.navigate_view — instantiates AboutView with appDataCache dependency  _provisional · code, git_
- **R1210** — user management UI is requested → vaadin.navigate_view — instantiates UserManagementView component with appDataCache dependency  _provisional · code, git_
- **R1211** — cancel button is clicked → vaadin.navigate_view — clears username selection and closes login popup without authentication attempt  _provisional · code, git_
- **R1212** — login succeeds or fails → vaadin.navigate_view — refreshes login status display  _provisional · code, git_
- **R1214** — user registration succeeds → vaadin.navigate_view — closes registration popup, opens login popup with new user pre-selected  _provisional · code, git_
- **R1216** — MainView initialization → vaadin.navigate_view — HelloView is shown as initial sub-view on startup  _provisional · code, git_
- **R1217** — view component is to be displayed in a layout → vaadin.navigate_view — transitions to a different view by clearing the target layout, adding the new component, and tracking it as current  _provisional · code, git_
- **R1218** — navigation to a category by caption string → vaadin.navigate_view — locates accordion tab index by matching caption string against tab captions  _provisional · code, git_
- **R1219** — no tab matches the requested caption → returns -1 when no accordion tab has the given caption (sentinel for not-found)  _provisional · code, git_
- **R1220** — MainView attaches with no authenticated user → vaadin.navigate_view — shows HelloView as the default subview in subview-content container  _provisional · code, git_
- **R1221** — test setup for MainView UI unit tests → vaadin.navigate_view — instantiates MainView test instance and attaches it to mocked UI for component testing  _provisional · code, git_
- **R1223** — user has Guest role → vaadin.navigate_view — users button visibility is set to false for Guest role  _provisional · code, git_
- **R1224** — MainView initialization after security context change → vaadin.navigate_view — MainView is re-created and set as UI content to pick up new security context  _provisional · code, git_
- **R1226** — test execution for AboutView → vaadin.navigate_view — creates and sets AboutView as UI content for testing  _provisional · code, git_
- **R1227** — user clicks on Accordion tab at index 1 (Electronics category) → vaadin.navigate_view — clicking Accordion tab index 1 triggers interaction via test(accordion).click(1)  _provisional · code, git_
- **R1230** — user clicks add-category button after login → vaadin.navigate_view — opens category creation dialog (identified by add-category-save button)  _provisional · code, git_
- **R1232** — edit button is clicked → vaadin.navigate_view — edit category dialog is opened  _provisional · code, git_
- **R1235** — CategoryView initial state before any LoginChangeEvent → navigation.restrict_view — add-category button starts hidden (default unauthenticated state)  _provisional · code, git_
- **R1241** — user clicks Switch data set button → vaadin.navigate_view — switches the active dataset to DATABASE mode  _provisional · code, git_
- **R1242** — cancelling add-product dialog → vaadin.navigate_view — simulates clicking cancel button to close dialog  _provisional · code, git_
- **R1247** — dialog title verification → vaadin.navigate_view — asserts dialog caption equals 'Edit Product'  _provisional · code, git_
- **R1249** — user login state changes to logged-out → vaadin.navigate_view — hides Add Product button when user logs out  _provisional · code, git_
- **R1501** — ProductView is attached to the UI → vaadin.navigate_view — invokes parent attach lifecycle method  _provisional · code_
- **R1502** — accordion.getSelectedTab() returns null → vaadin.navigate_view — returns -1 when no tab is selected  _provisional · code_
- **R1504** — selected tab is found in accordion component list → vaadin.navigate_view — returns the zero-based index of the selected tab  _provisional · code_
- **R1505** — selected tab is not found in accordion component list (defensive fallback) → vaadin.navigate_view — returns -1 when selected tab cannot be located in component list  _provisional · code_
- **R1508** — AboutView registration query → vaadin.navigate_view — registers to handle MESSAGE entity type (declares which entity types this view responds to)  _provisional · code_
- **R1509** — test needs ProductView without real implementation → vaadin.navigate_view — overrides createProductView to return MockProductView for isolated testing  _provisional · code_
- **R1510** — test needs CategoryView without real implementation → vaadin.navigate_view — overrides createCategoryView to return MockCategoryView for isolated testing  _provisional · code_
- **R1511** — test needs UserManagementView without real implementation → vaadin.navigate_view — overrides createUserManagementView to return MockUserManagementView for isolated testing  _provisional · code_
- **R1512** — test needs AboutView without real implementation → vaadin.navigate_view — overrides createAboutView to return MockAboutView for isolated testing  _provisional · code_
- **R1506** — CategoryView initialisation → vaadin.navigate_view — view supports category navigation via Accordion with ComboBox  _provisional · comment_
- **R1201** — user role is ADMIN and user is logged in → vaadin.navigate_view — button visibility responds to login state change event with ADMIN role  _provisional · code, git_
- **R1202** — switching to DATABASE dataset in test → vaadin.navigate_view — simulates clicking 'Switch data set' button to change data source  _provisional · code, git_
- **R1203** — opening add-product dialog in test → vaadin.navigate_view — simulates clicking add-product button to open dialog  _provisional · code, git_
- **R1204** — after login → vaadin.navigate_view — opens add product dialog by clicking add-product-btn button  _provisional · code, git_
- **R1213** — MainView needs to display product data → vaadin.navigate_view — instantiates ProductView with appDataCache for product display  _provisional · code, git_
- **R1215** — MainView initialization → vaadin.navigate_view — navigation buttons trigger showView() to display corresponding view in content container  _provisional · code, git_
- **R1222** — user has ROLE_USER authority (regular user) → vaadin.navigate_view — re-creates MainView to pick up the security context and verifies users button visibility state  _provisional · code, git_
- **R1225** — iterating through three tabs (tabIndex 0 to 2) → vaadin.navigate_view — clicks each tab to switch view and retrieves selected tab content  _provisional · code, git_
- **R1229** — user not authenticated (guest user) → vaadin.navigate_view — button visibility is controlled based on authentication state  _provisional · code, git_
- **R1231** — user clicks edit button with id 'edit-category-btn' → vaadin.navigate_view — triggers dialog navigation when edit button is clicked  _provisional · code, git_
- **R1233** — database dataset is selected → vaadin.navigate_view — switching to database dataset changes the active data source  _provisional · code, git_
- **R1234** — accordion tab selection at index 1 → vaadin.navigate_view — test switches to 'Electronics' tab (non-first tab) by clicking accordion index 1  _provisional · code, git_
- **R1236** — switchDataSet_remembersDatabase test executes → vaadin.navigate_view — test verifies CategoryView stores DataSet.DATABASE after switch interaction  _provisional · code, git_
- **R1237** — UI test simulates switching data set twice → vaadin.navigate_view — simulates clicking the 'Switch data set' button twice to toggle from MOCK to DATABASE and back to MOCK  _provisional · code, git_
- **R1238** — test setup → vaadin.navigate_view — instantiates HelloView and sets it as UI content  _provisional · code, git_
- **R1239** — switch button clicked twice → vaadin.navigate_view — toggling data set twice returns to original MOCK data set  _provisional · code, git_
- **R1240** — user switches to database data set in ProductView → vaadin.navigate_view — clicking 'Switch data set' button transitions ProductView to use database-backed categories  _provisional · code, git_
- **R1243** — test switches to database dataset → vaadin.navigate_view — clicks 'Switch data set' button to change data source  _provisional · code, git_
- **R1244** — user clicks switch dataset button → vaadin.navigate_view — switches data set via button click interaction  _provisional · code, git_
- **R1245** — user logs out (role becomes GUEST) → vaadin.navigate_view — button visibility responds to login state change event with GUEST role  _provisional · code, git_
- **R1246** — edit button interaction → vaadin.navigate_view — locates Button by id 'edit-product-btn' and triggers click  _provisional · code, git_
- **R1248** — user has ADMIN role and edit button is clicked → vaadin.navigate_view — opens product edit form when edit button is clicked  _provisional · code, git_
- **R1250** — test setup for user management view → vaadin.navigate_view — MockUserManagementView is instantiated with admin privileges and set as UI content  _provisional · code, git_
- **R1251** — LoginChangeEvent with Role.USER is received → vaadin.navigate_view — handles login change event to update view state based on role  _provisional · code, git_
- **R1503** — accordion.getSelectedTab() is non-null → vaadin.navigate_view — iterates through accordion tabs to find the index of the selected tab  _provisional · code_
- **R1507** — CategoryView provides navigation → vaadin.navigate_view — provides ComboBox for category navigation  _provisional · comment_
- **R1513** — ProductView test execution → vaadin.query_component — test locates Chart component via TestBench selector  _provisional · code_
- **R1252** — Category matching the name is not found in the ComboBox items → returns null when no Category with the given name exists  _provisional · code, git_
- **R1514** — CategoryView is asked which entity types it handles → vaadin.register_view_for_entity_type — registers the view to handle CATEGORY entities only  _provisional · code_
- **R1515** — CategoryView navigation → vaadin.render_accordion — displays categories in an Accordion component with ComboBox for navigation  _provisional · comment_
- **R876** — ProductView is rendered → vaadin.render_grid — ProductView contains a HorizontalSplitPanel component  _corroborated · code, comment, git_
- **R878** — CategoryView initialization → vaadin.render_grid — displays categories in an Accordion component with synchronized ComboBox navigation  _corroborated · code, comment, git_
- **R880** — ProductView grid filters applied to mock dataset (Book A: Books, stock 5; Gadget B: Electronics, stock 0; Book C: Books+Electronics, stock 2) → vaadin.render_grid — displays exactly one product (Book C) when filtering by Electronics category and stock >= 1, excluding Gadget B (Electronics but stock 0) and Book A (no Electronics category)  _corroborated · code, comment, git_
- **R881** — price filter set to maximum threshold of 2, applied to mock dataset (Book A 12.99, Gadget B 99.00, Book C 7.50) → vaadin.render_grid — returns exactly two products (Book A and Book C) that satisfy the price constraint; excludes Gadget B which exceeds threshold  _corroborated · code, comment, git_
- **R883** — price minimum filter receives negative numeric input ("-3") → vaadin.render_grid — grid displays all three products from the mock dataset (Books A, Gadget B, Book C)  _corroborated · code, comment, git_
- **R1364** — category filter is set to 'Books' → vaadin.render_grid — renders filtered product collection in grid (displays two products: Book A and Book C)  _corroborated · code, comment_
- **R1365** — availability filter set to DISCONTINUED → vaadin.render_grid — renders exactly one product (Book C) when DISCONTINUED filter is applied to the mock dataset  _corroborated · code, comment_
- **R1376** — product name filter value is 'Book' and dataset contains 'Book A' and 'Book C' → vaadin.render_grid — returns exactly two products matching the substring filter  _corroborated · code, comment_
- **R1377** — name filter receives whitespace-only input → vaadin.render_grid — grid displays all three products from MOCK data set (Book A, Gadget B, Book C)  _corroborated · code, comment_
- **R1380** — stock minimum filter receives invalid input 'xyz' → vaadin.render_grid — renders grid with all 3 mock products (Book A, Gadget B, Book C) when filter validation fails  _corroborated · code, comment_
- **R1382** — stock minimum filter receives negative input value → vaadin.render_grid — grid displays all three products (Book A, Gadget B, Book C) when negative stock value is provided  _corroborated · code, comment_
- **R1384** — minimum stock filter set to zero → vaadin.render_grid — grid displays three products from the mock dataset  _corroborated · code, comment_
- **R875** — UserManagementView is rendered → vaadin.render_grid — displays users in a Grid component with id 'users-grid'  _provisional · code, comment, git_
- **R877** — availability filter set to AVAILABLE → vaadin.render_grid — filters product grid to show only products with AVAILABLE status  _provisional · code, comment, git_
- **R879** — availability filter set to COMING → vaadin.render_grid — display filtered product collection in grid component (one COMING product expected)  _provisional · code, comment, git_
- **R882** — price range filter with min=10, max=50 applied to mock dataset → vaadin.render_grid — renders filtered result set containing only products within specified price range  _provisional · code, comment, git_
- **R1410** — test execution for UserManagementView with admin role → vaadin.render_grid — verifies the title label is present and displays 'User Management'  _provisional · code, comment_
- **R1253** — AboutView is rendered with a checkbox component → vaadin.render_grid — checkbox component is displayed in a HorizontalLayout top row  _provisional · code, git_
- **R1254** — AboutView is rendered → vaadin.render_grid — info label component is present in the view with id 'info-label'  _provisional · code, git_
- **R1255** — AboutView is rendered and displayed → vaadin.render_grid — AboutView contains a CheckBox component with caption 'Show details'  _provisional · code, git_
- **R1256** — AboutView is rendered → vaadin.render_grid — AboutView contains a TabSheet component with exactly 3 tabs  _provisional · code, git_
- **R1257** — AboutView is rendered → vaadin.render_grid — top row is a HorizontalLayout containing at least a Label and a CheckBox  _provisional · code, git_
- **R1258** — AboutView is rendered in the UI → vaadin.render_grid — content labels containing 'dummy content for tab' are rendered visible in the view  _provisional · code, git_
- **R1260** — MainView initialization → vaadin.render_grid — creates navigation bar with HorizontalLayout containing version label, navigation buttons, and login layout  _provisional · code, git_
- **R1261** — MainView initialization → vaadin.render_grid — creates sub-view content container using CssLayout with full width  _provisional · code, git_
- **R1262** — MainView initialization → vaadin.render_grid — navigation bar buttons appear in order: Hello, About, Categories, Products, Users, with login layout right-aligned  _provisional · code, git_
- **R1264** — MainView initialization → vaadin.render_grid — login layout is given expand ratio of 1.0 to push it to the right side of navigation bar  _provisional · code, git_
- **R1265** — ProductView grid is rendered → vaadin.render_grid — grid displays Product Name column with caption 'Product Name'  _provisional · code, git_
- **R1266** — ProductView grid is rendered → vaadin.render_grid — grid displays Price column with caption 'Price'  _provisional · code, git_
- **R1267** — ProductView grid is rendered → vaadin.render_grid — grid displays Availability column with caption 'Availability'  _provisional · code, git_
- **R1268** — ProductView grid is rendered → vaadin.render_grid — grid displays In Stock column with caption 'In Stock'  _provisional · code, git_
- **R1269** — ProductView grid is rendered → vaadin.render_grid — grid displays Categories column with caption 'Categories'  _provisional · code, git_
- **R1270** — ProductView UI is rendered with a products grid → vaadin.render_grid — products grid component is displayed with caption 'Products'  _provisional · code, git_
- **R1272** — ProductView UI layout is rendered → vaadin.render_grid — the left side of the split panel contains a Grid component for displaying product data  _provisional · code, git_
- **R1277** — MainView attaches → vaadin.render_grid — displays version label with value 'V8 / SB2'  _provisional · code, git_
- **R1279** — admin edit button clicked → vaadin.render_grid — text area with id 'admins-text-area' becomes visible  _provisional · code, git_
- **R1280** — admin edit button clicked → vaadin.render_grid — label with id 'admins-note' becomes hidden  _provisional · code, git_
- **R1281** — admin edit button clicked → vaadin.render_grid — button with id 'admin-edit' becomes hidden  _provisional · code, git_
- **R1285** — user is admin → vaadin.render_grid — creates VerticalLayout with margin disabled and adds title label with ID 'user-management-title' and text 'User Management'  _provisional · code, git_
- **R1286** — UserManagementView is accessed by user with admin role → vaadin.render_grid — renders UserManagementView with title label displaying 'User Management'  _provisional · code, git_
- **R1287** — ProductView filter UI is rendered → vaadin.render_grid — clear filters button exists in the UI (mechanism realising product filtering capability)  _provisional · code, git_
- **R1288** — ProductView filter row is rendered → vaadin.render_grid — category filter ComboBox component exists in the UI  _provisional · code, git_
- **R1289** — user has ADMIN role AND a product is selected in the grid → vaadin.render_grid — edit product button is visible (UI reflects selection state and role)  _provisional · code, git_
- **R1291** — user is not logged in (guest access) → vaadin.render_grid — user grid is not rendered for guest users  _provisional · code, git_
- **R1293** — login UI layout construction → vaadin.render_grid — assembles horizontal layout containing user label, login popup, register popup, login toggle, and register button with middle-left alignment  _provisional · code, git_
- **R1295** — ProductView filter header row is created → vaadin.render_grid — appends a filter header row to the grid component  _provisional · code, git_
- **R1296** — price filter fields are laid out → vaadin.render_grid — arranges price min and max fields in a horizontal layout with equal expand ratios  _provisional · code, git_
- **R1297** — ProductView initialisation → vaadin.render_grid — displays products in a grid with columns for name, price, availability, stock count, and categories  _provisional · code, git_
- **R1299** — ProductView UI needs category filter populated → vaadin.render_grid — refreshes category combo box by collecting categories from current products and setting them as items  _provisional · code, git_
- **R1300** — categoryComboBox is null → vaadin.render_grid — returns early without action when combo box component is not initialized  _provisional · code, git_
- **R1301** — chart receives product list with categories → vaadin.render_grid — aggregates stock counts by category name from product list  _provisional · code, git_
- **R1302** — product has null categories → skips product when categories collection is null (defensive null-handling)  _provisional · code, git_
- **R1303** — product has null stock count → treats null stock count as zero when aggregating  _provisional · code, git_
- **R1304** — category has zero or negative aggregated stock → displays 0.5 as minimum value for categories with non-positive stock (prevents empty pie slices)  _provisional · code, git_
- **R1306** — user data change broadcast received and UI instance exists → vaadin.render_grid — updates grid items with current user list  _provisional · code, git_
- **R1307** — UserManagementView requests entity types to manage → vaadin.render_grid — declares USER as the managed entity type for the grid  _provisional · code, git_
- **R1308** — data set is switched → vaadin.render_grid — refreshes view with categories from the newly selected data set  _provisional · code, git_
- **R1312** — AboutView constructor is invoked → vaadin.render_grid — disables margin on the layout (setMargin(false))  _provisional · code, git_
- **R1313** — AboutView is initialized → vaadin.render_grid — constructs UI layout with horizontal row, label, checkbox, and tabsheet with three tabs  _provisional · code, git_
- **R1314** — user is admin → vaadin.render_grid — applies left margin to note layout  _provisional · code, git_
- **R1315** — MainView attaches → vaadin.render_grid — displays user label with value 'User: Guest (GUEST)' for unauthenticated session  _provisional · code, git_
- **R1316** — users button element in navigation → vaadin.render_grid — users button with id 'nav-users' is rendered in the navigation bar  _provisional · code, git_
- **R1319** — info label is rendered → vaadin.render_grid — info label uses HTML content mode (not plain text or preformatted)  _provisional · code, git_
- **R1324** — checking the 'Show details' checkbox → vaadin.render_grid — details component (second component in each tab's VerticalLayout) becomes visible in all three tabs simultaneously  _provisional · code, git_
- **R1325** — user lacks admin role → vaadin.render_grid — Button component with id 'admin-edit' has visibility set to false  _provisional · code, git_
- **R1326** — user with Role.USER logs in → vaadin.render_grid — button with id 'admin-edit' has isVisible() return false  _provisional · code, git_
- **R1328** — TabSheet tab at index 0 → vaadin.render_grid — first tab caption is 'Tab 1' (test verifies tab labeling)  _provisional · code, git_
- **R1329** — TabSheet tab at index 1 → vaadin.render_grid — second tab caption is 'Tab 2' (test verifies tab labeling)  _provisional · code, git_
- **R1330** — TabSheet tab at index 2 → vaadin.render_grid — third tab caption is 'Tab 3' (test verifies tab labeling)  _provisional · code, git_
- **R1335** — test execution for CategoryView UI → vaadin.render_grid — Add Category button is rendered with id 'add-category-btn'  _provisional · code, git_
- **R1336** — add-category dialog cancelled → vaadin.render_grid — accordion component count remains unchanged (3 tabs)  _provisional · code, git_
- **R1337** — CategoryView is rendered → vaadin.render_grid — displays an Accordion component with exactly 3 tabs  _provisional · code, git_
- **R1338** — new category added on mock dataset → vaadin.render_grid — accordion displays 4 categories (3 existing mock + 1 newly added) with correct caption  _provisional · code, git_
- **R1339** — CategoryView UI is rendered → vaadin.render_grid — UI contains a ComboBox component with caption 'Open section'  _provisional · code, git_
- **R1341** — CategoryView is instantiated in test context → vaadin.render_grid — CategoryView renders a Label component (first UI component is present)  _provisional · code, git_
- **R1344** — second CategoryView is created with remembered DATABASE data set → vaadin.render_grid — accordion displays database categories (Furniture) from appDataCache  _provisional · code, git_
- **R1348** — CategoryView is rendered with mock data initially → vaadin.render_grid — accordion displays 3 mock category tabs on initial render  _provisional · code, git_
- **R1349** — CategoryView renders database categories after switch → vaadin.render_grid — accordion displays 2 database category tabs with correct captions ('Furniture', 'Clothing')  _provisional · code, git_
- **R1350** — switch data button is clicked once (from mock to database) → vaadin.render_grid — accordion is rendered with database categories (1 tab from appDataCache.getCategories())  _provisional · code, git_
- **R1351** — switch data button is clicked twice (from mock to database, then back to mock) → vaadin.render_grid — accordion is re-rendered with mock categories (3 tabs: Books, Electronics, Garden)  _provisional · code, git_
- **R1353** — HelloView is rendered in the UI → vaadin.render_grid — HelloView contains an intro label component  _provisional · code, git_
- **R1356** — HelloView is rendered in a UI test → vaadin.render_grid — HelloView contains an Image component  _provisional · code, git_
- **R1357** — HelloView Image component is rendered → vaadin.render_grid — Image component has 'hello-image' style applied  _provisional · code, git_
- **R1359** — HelloView is set as UI content → vaadin.render_grid — HelloView renders with at least one Label component present  _provisional · code, git_
- **R1361** — HelloView is rendered and one required field is filled → vaadin.render_grid — progress bar displays 0.5 when one of two required fields is filled  _provisional · code, git_
- **R1362** — HelloView is instantiated and set as UI content → vaadin.render_grid — ProgressBar component is present in the view  _provisional · code, git_
- **R1370** — after clearing filters → vaadin.render_grid — pie chart data series contains 2 data points (one per category)  _provisional · code, git_
- **R1371** — name filter set to 'Gadget' AND availability filter set to AVAILABLE → vaadin.render_grid — grid component displays zero rows when no products satisfy the active filter combination  _provisional · code, git_
- **R1372** — ProductView filter row is rendered → vaadin.render_grid — availability filter UI component exists in the product view filter row  _provisional · code, git_
- **R1374** — test needs to locate a category by name in the filter ComboBox → vaadin.render_grid — retrieves Category from ComboBox's ListDataProvider by filtering on name match  _provisional · code, git_
- **R1375** — test needs to locate the products grid component → vaadin.render_grid — locates Grid component by ID 'products-grid' using TestBench query syntax  _provisional · code, git_
- **R1383** — name filter set to 'Gadget' on MOCK data set → vaadin.render_grid — grid displays filtered results (1 product matching 'Gadget')  _provisional · code, git_
- **R1386** — user is not authenticated (guest user) → vaadin.render_grid — Add Product button is rendered with id 'add-product-btn' and visibility set to false  _provisional · code, git_
- **R1387** — product.create invoked with mock dataset active → vaadin.render_grid — grid displays 4 products after adding one (3 mock + 1 new)  _provisional · code, git_
- **R1388** — ProductView button bar is populated → vaadin.render_grid — the button bar contains a Button component with caption 'Edit Product'  _provisional · code, git_
- **R1389** — ProductView edit product button UI component → vaadin.render_grid — edit product button exists with id 'edit-product-btn' and caption 'Edit Product'  _provisional · code, git_
- **R1390** — product selection in grid → vaadin.render_grid — grid supports single-select mode for product selection  _provisional · code, git_
- **R1392** — ProductView UI test execution → vaadin.render_grid — grid component displays product collection  _provisional · code, git_
- **R1394** — grid item details not yet opened → grid item details are not visible initially before user interaction  _provisional · code, git_
- **R1395** — ProductView UI test execution → vaadin.render_grid — verifies products grid renders with exactly 5 columns  _provisional · code, git_
- **R1397** — ProductView initial state (before login) → ui.push_update — Add Product button starts hidden  _provisional · code, git_
- **R1401** — ProductView UI component is rendered → vaadin.render_grid — ProductView has no margin (margin disabled on all sides)  _provisional · code, git_
- **R1404** — user service returns empty list → vaadin.render_grid — grid component with id 'users-grid' is rendered even when data collection is empty  _provisional · code, git_
- **R1405** — user is not logged in (guest) → vaadin.render_grid — access denied label with id 'access-denied-label' is present in the UI  _provisional · code, git_
- **R1406** — user is non-admin (lacks admin role) → vaadin.render_grid — user management grid is not rendered for non-admin user  _provisional · code, git_
- **R1407** — rendering the role change column for the current user → vaadin.render_grid — creates a disabled ComboBox in the change-role-column for the current user (adminUser)  _provisional · code, git_
- **R1408** — rendering the actions column for the current user → vaadin.render_grid — creates a disabled delete Button in the actions-column for the current user (adminUser)  _provisional · code, git_
- **R1409** — test setup for UserManagementView → vaadin.render_grid — attaches MockUserManagementView to UI content for testing  _provisional · code, git_
- **R1411** — UserManagementView is rendered → vaadin.render_grid — UserManagementView has no margin (margin.hasAll() returns false)  _provisional · code, git_
- **R1520** — AboutView is rendered with a TabSheet component → vaadin.render_grid — TabSheet component is rendered in the view  _provisional · code_
- **R1521** — ProductView UI is rendered → vaadin.render_grid — the left side of the split panel contains a button bar (HorizontalLayout) with UI controls  _provisional · code_
- **R1522** — ProductView UI structure is rendered → vaadin.render_grid — the left side of a HorizontalSplitPanel contains a button bar (HorizontalLayout) with an 'Edit Product' button  _provisional · code_
- **R1523** — ProductView constructor is invoked → vaadin.render_grid — initialises mockProducts collection via sortedProducts() for grid display  _provisional · code_
- **R1524** — ProductView constructor is invoked → vaadin.render_grid — disables margin on the layout component  _provisional · code_
- **R1525** — ProductView button bar is rendered → vaadin.render_grid — the button bar contains a button with caption 'Switch data set'  _provisional · code_
- **R1526** — ProductView button bar is rendered → vaadin.render_grid — the button bar contains a button with caption 'Add Product'  _provisional · code_
- **R1527** — users grid is configured → vaadin.render_grid — grid includes username column with id 'username-column'  _provisional · code_
- **R1528** — users grid is configured → vaadin.render_grid — grid includes role column with id 'role-column'  _provisional · code_
- **R1529** — view is attached to UI → vaadin.render_grid — builds view displaying user management grid  _provisional · code_
- **R1534** — CategoryView UI component structure → vaadin.render_grid — Add Category button exists with id 'add-category-btn' and caption 'Add Category'  _provisional · code_
- **R1535** — CategoryView is rendered → vaadin.render_grid — displays a Label component containing welcome text  _provisional · code_
- **R1536** — availability filter is set to null → vaadin.render_grid — grid renders all products when filter value is null (realises the show-all contract)  _provisional · code_
- **R1537** — user selects Electronics category in category filter → vaadin.render_grid — grid displays filtered product collection  _provisional · code_
- **R1540** — name filter is set to empty string → vaadin.render_grid — grid re-renders to display all 3 products when filter value is cleared  _provisional · code_
- **R1541** — name filter is set to 'Book' → vaadin.render_grid — grid renders 2 products matching the filter criteria  _provisional · code_
- **R1542** — product name filter receives text with no matching products → vaadin.render_grid — grid displays zero rows when filter yields no matches  _provisional · code_
- **R1543** — ProductView UI test execution → vaadin.render_grid — grid component displays product collection  _provisional · code_
- **R1544** — ProductView grid component in test environment → vaadin.render_grid — retrieves and displays Product items in a grid component identified as 'products-grid'  _provisional · code_
- **R1545** — ProductView UI layout is rendered → vaadin.render_grid — the UI contains a HorizontalSplitPanel with a VerticalLayout as the second (right) component  _provisional · code_
- **R1547** — UserManagementView grid is rendered → grid includes 'change-role-column' column for role modification  _provisional · code_
- **R1538** — test dataset contains Book A (12.99 €, AVAILABLE, stock 5, Books), Gadget B (99.00 €, COMING, stock 0, Electronics), Book C (7.50 €, DISCONTINUED, stock 2, Books+Electronics) → vaadin.render_grid — grid displays product collection from mock data source  _provisional · comment_
- **R1354** — HelloView intro label is queried → vaadin.render_grid — intro label is present (not null) in the view  _provisional · code, git_
- **R1259** — AboutView is rendered in UI → vaadin.render_grid — details labels (containing 'Dummy details for tab') are hidden by default  _provisional · code, git_
- **R1263** — MainView initialization → vaadin.render_grid — assigns DOM IDs to all navigation components for testing/styling (main-nav, nav-version, nav-hello, nav-about, nav-categories, nav-products, nav-users, nav-login-layout, subview-content)  _provisional · code, git_
- **R1271** — ProductView UI is rendered → vaadin.render_grid — ProductView contains a pie chart component (Chart instance present in component hierarchy)  _provisional · code, git_
- **R1273** — UserManagementView is rendered with a users grid → vaadin.render_grid — the users grid component is displayed with caption 'Users'  _provisional · code, git_
- **R1275** — ProductView UI contains a button for switching data sets → vaadin.render_grid — UI includes a Button component with caption 'Switch data set'  _provisional · code, git_
- **R1276** — MainView attaches → vaadin.render_grid — builds navigation bar containing version label, user label, 5 buttons, and login layout (7 components total)  _provisional · code, git_
- **R1278** — MainView attaches → vaadin.render_grid — includes login button in navigation bar  _provisional · code, git_
- **R1282** — user clicks on a grid row when another row's details are already open → vaadin.render_grid — retrieves Product items from grid for testing (first and second items)  _provisional · code, git_
- **R1283** — user clicks on a grid row when another row's details are already open → vaadin.render_grid — simulates grid row clicks via test helper  _provisional · code, git_
- **R1284** — user clicks on a grid row when another row's details are already open → vaadin.render_grid — verifies details visibility state for grid items  _provisional · code, git_
- **R1290** — user has ADMIN role AND a product is selected in the grid → vaadin.render_grid — retrieves first item from products grid for selection  _provisional · code, git_
- **R1292** — user is not logged in (guest access) → vaadin.render_grid — no action buttons are rendered for guest users  _provisional · code, git_
- **R1298** — ProductView is initialised → vaadin.render_grid — displays pie chart on right side showing product data visualisation  _provisional · code, git_
- **R1305** — chart configuration → vaadin.render_grid — configures pie chart with title 'Stock by Category', point selection enabled, and pointer cursor  _provisional · code, git_
- **R1309** — broadcast event received AND current dataset is DATABASE → vaadin.render_grid — refreshes category view display with database categories and pending selection name  _provisional · code, git_
- **R1310** — button click event fires → vaadin.render_grid — adds a Label component to the vertical layout container displaying the formatted name and date  _provisional · code, git_
- **R1311** — HelloView constructor is invoked → vaadin.render_grid — displays a responsive layout containing form content and an image  _provisional · code, git_
- **R1317** — test setup for ADMIN user → spring_security.check_authority — simulates ADMIN login by setting SecurityContextHolder authentication with ROLE_ADMIN authority  _provisional · code, git_
- **R1318** — AboutView is rendered in the UI → vaadin.render_grid — AboutView contains a Label with text 'This is the About view.'  _provisional · code, git_
- **R1320** — AboutView UI test execution → vaadin.render_grid — verifies that the admin's note label is present in the rendered AboutView  _provisional · code, git_
- **R1321** — AboutView is instantiated in test → vaadin.render_grid — AboutView renders a Label component (UI component rendering verified)  _provisional · code, git_
- **R1322** — detail labels exist after checkbox checked → vaadin.render_grid — iterates all Label components and verifies visibility of labels containing 'Dummy details for tab'  _provisional · code, git_
- **R1323** — each tab content layout examined → vaadin.render_grid — retrieves second component (index 1) from VerticalLayout as the details component and verifies visibility  _provisional · code, git_
- **R1327** — messageService returns null → vaadin.render_grid — retrieves Label component by id 'admins-note' for display  _provisional · code, git_
- **R1332** — CategoryView accordion component is rendered with three category tabs → vaadin.render_grid — each accordion tab contains a VerticalLayout with at least one component (dummy content)  _provisional · code, git_
- **R1333** — CategoryView accordion on initial load → vaadin.render_grid — queries accordion for selected tab and verifies its caption  _provisional · code, git_
- **R1334** — CategoryView accordion component is rendered → vaadin.render_grid — accordion displays three product category tabs with captions 'Books', 'Electronics', and 'Garden' in that order  _provisional · code, git_
- **R1340** — CategoryView UI is rendered → vaadin.render_grid — UI contains a button captioned 'Switch data set'  _provisional · code, git_
- **R1342** — edit category button queried by id 'edit-category-btn' → vaadin.render_grid — retrieves button component from UI component tree (realises visibility check)  _provisional · code, git_
- **R1343** — new CategoryView is constructed with a remembered data set → vaadin.render_grid — CategoryView populates accordion with categories from the remembered data set  _provisional · code, git_
- **R1345** — category is successfully updated → vaadin.render_grid — refreshes accordion to display updated category name while maintaining same tab count  _provisional · code, git_
- **R1346** — test setup for CategoryView UI tests → vaadin.render_grid — instantiates MockCategoryView with mocked dependencies and sets it as UI content  _provisional · code, git_
- **R1347** — test execution starts → vaadin.render_grid — verifies Add Category button starts hidden before login  _provisional · code, git_
- **R1352** — button clicked in test → vaadin.render_grid — iterates through Label components to verify presence of expected content  _provisional · code, git_
- **R1355** — HelloView is rendered in the UI → vaadin.render_grid — HelloView contains a Button component with caption 'Add a line of text below'  _provisional · code, git_
- **R1358** — HelloView is rendered in the UI → vaadin.render_grid — HelloView contains a HorizontalLayout with style name 'hello-content' (responsive row layout)  _provisional · code, git_
- **R1360** — test setup for HelloView → vaadin.render_grid — HelloView is set as UI content for testing  _provisional · code, git_
- **R1363** — HelloView is instantiated and set as UI content → vaadin.render_grid — ProgressBar component is rendered and accessible via test selector  _provisional · code, git_
- **R1366** — user clicks clear filters button → vaadin.render_grid — grid component re-renders to display all products after filter state is cleared  _provisional · code, git_
- **R1367** — category filter is set to null → vaadin.render_grid — grid component re-renders to show all products when filter is cleared  _provisional · code, git_
- **R1368** — category filter is set to Books → vaadin.render_grid — grid component filters and displays products matching the selected category  _provisional · code, git_
- **R1369** — clear filters button is clicked → vaadin.render_grid — retrieves chart configuration and data series from Chart component  _provisional · code, git_
- **R1373** — availability filter is set to AVAILABLE (shows only available products) → vaadin.render_grid — pie chart data series is updated to reflect the filtered product set (not empty after filtering)  _provisional · code, git_
- **R1378** — price filter set to value exactly matching a product price → vaadin.render_grid — grid displays all matching products when price equals the maximum filter value  _provisional · code, git_
- **R1379** — test setup for ProductViewFilterTest → vaadin.render_grid — instantiates MockProductView with mocked cache and sets as UI content  _provisional · code, git_
- **R1381** — minimum stock threshold filter set to 1 → vaadin.render_grid — grid displays only products meeting the stock filter criterion  _provisional · code, git_
- **R1385** — data set switch occurs → vaadin.render_grid — grid re-renders with filter constraints applied to new data source  _provisional · code, git_
- **R1391** — product selection required for edit → vaadin.render_grid — retrieves Grid component by id 'products-grid' and selects first item  _provisional · code, git_
- **R1393** — ProductViewTest verifies grid details visibility → vaadin.render_grid — grid component displays product data and supports details expansion via click interaction  _provisional · code, git_
- **R1396** — ProductView instance is recreated with remembered state → vaadin.render_grid — second view instance renders grid with database products when remembered data set is DATABASE  _provisional · code, git_
- **R1398** — ProductView UI renders a pie chart → vaadin.render_grid — pie chart component displays at least one data series (mechanism verifying chart has series)  _provisional · code, git_
- **R1399** — ProductView UI is rendered → vaadin.render_grid — ProductView contains a Grid component with id 'products-grid' for displaying Product entities  _provisional · code, git_
- **R1400** — test execution for ProductView → verifies presence of products-grid Grid component in ProductView via UI testing  _provisional · code, git_
- **R1402** — user role change interaction on non-current user → vaadin.render_grid — Grid component renders a 'change-role-column' with role ComboBoxes for each user  _provisional · code, git_
- **R1403** — UserManagementView is rendered with a users grid → vaadin.render_grid — grid component displays user collection with an actions column identified as 'actions-column'  _provisional · code, git_
- **R1519** — AboutView is rendered in a UI → vaadin.render_grid — TabSheet component is rendered with selectable tabs  _provisional · code_
- **R1530** — CategoryView needs to refresh displayed categories → vaadin.render_grid — delegates to overloaded refreshView(categories, null) to render category collection  _provisional · code_
- **R1531** — accordion needs to display categories → vaadin.render_grid — clears existing accordion tabs and populates accordion with one tab per category  _provisional · code_
- **R1532** — accordion tab content is created for a category → vaadin.render_grid — creates dummy placeholder content showing the category name  _provisional · code_
- **R1533** — AboutView is rendered with a TabSheet containing three tabs → vaadin.render_grid — each of the three tabs contains a VerticalLayout with at least two components (content label and other content)  _provisional · code_
- **R1546** — ProductView UI layout is rendered → vaadin.render_grid — the right side of the split panel contains a Chart component among its children  _provisional · code_
- **R1539** — ProductView displays product catalogue → vaadin.render_grid — view renders product grid with MOCK dataset (Book A €12.99 AVAILABLE stock 5 Books; Gadget B €99.00 COMING stock 0 Electronics; Book C €7.50 DISCONTINUED stock 2 Books+Electronics)  _provisional · comment_
- **R1548** — ProductView add-product button visibility state when user is not logged in → vaadin.enable_ui_element — add-product button starts hidden (initial state before any login event)  _provisional · code_
- **R1415** — no VaadinSession is available → restoreSecurityContext leaves SecurityContextHolder unchanged (null remains null)  _provisional · code, git_
- **R1417** — user clicks edit button for selected category → vaadin.show_dialog — opens category edit dialog via edit-category-btn button  _provisional · code, git_
- **R1416** — LoginChangeEvent fired with isLoggedIn=true → user.authenticate — view responds to login state change by updating UI element visibility  _provisional · code, git_
- **R1418** — user is not logged in (guest) and clicks login toggle → vaadin.show_notification — opens login popup for user authentication  _provisional · code, git_
- **R1419** — user clicks register button → vaadin.show_notification — opens register popup for new user account creation  _provisional · code, git_
- **R1420** — LoginChangeEvent with role ADMIN received → vaadin.show_notification — AboutView responds to login change event by showing admin-edit button  _provisional · code, git_
- **R1421** — LoginChangeEvent with role USER received → vaadin.show_notification — AboutView responds to login change event by hiding admin-edit button  _provisional · code, git_
- **R1422** — LoginChangeEvent received with authenticated=true and role=ADMIN → vaadin.show_notification — CategoryView responds to login events by updating edit button visibility based on role  _provisional · code, git_
- **R1423** — LoginChangeEvent received with authenticated=false and role=GUEST → vaadin.show_notification — CategoryView responds to logout events by hiding edit button  _provisional · code, git_
- **R1424** — draft restore dialog is shown → ui.push_update — sets dialog caption to 'Draft Found'  _provisional · code, git_
- **R1425** — user is non-admin (lacks admin role) → vaadin.show_notification — access denied label with id 'access-denied-label' is displayed  _provisional · code, git_
- **R1426** — user role changes from ADMIN to USER mid-session → vaadin.show_notification — displays access denied label when role becomes non-admin  _provisional · code, git_
- **R884** — testing combined filter logic → vaadin.validate_binder — verifies that product 'Gadget B' (status COMING) is excluded when availability filter requires AVAILABLE  _provisional · code, comment, git_
- **R1429** — button click event fires → vaadin.validate_binder — validates two binders (binder1, binder2) before processing input  _provisional · code, git_
- **R1434** — admin user blurs text area with whitespace-padded input → vaadin.validate_binder — text area blur triggers validation that trims whitespace before calling messageService.updateMessage  _provisional · code, git_
- **R1435** — text area blur event fires with XSS payload → vaadin.validate_binder — invokes SanitizationUtil.sanitizeHtml with Safelist.none() to strip script tags and content  _provisional · code, git_
- **R1439** — HelloView is rendered with required fields → vaadin.validate_binder — styled required field shows required indicator (isRequiredIndicatorVisible returns true)  _provisional · code, git_
- **R1440** — HelloView is rendered with required fields → vaadin.validate_binder — normal required field shows required indicator (isRequiredIndicatorVisible returns true)  _provisional · code, git_
- **R1427** — role value changes and event is user-originated → vaadin.validate_binder — ignores null role values (returns early without update)  _provisional · code, git_
- **R1428** — TextField requires validation without data binding → vaadin.validate_binder — creates a Binder with required-field validation but no-op getter/setter (validation-only binding)  _provisional · code, git_
- **R1430** — HelloView left side is rendered → vaadin.validate_binder — required fields are validated through Binder instances (values not actually used, validation structure only)  _provisional · code, git_
- **R1431** — test helper asserting single subview of expected type in container → vaadin.validate_binder — verifies container holds exactly one component of the expected type  _provisional · code, git_
- **R1432** — type assertion failure → vaadin.validate_binder — provides diagnostic message showing expected type simple name and actual type name on mismatch  _provisional · code, git_
- **R1433** — test execution against AboutView → vaadin.validate_binder — verifies the presence of Label and CheckBox components in the top row by iterating through components and checking instance types  _provisional · code, git_
- **R1436** — button clicked multiple times → vaadin.validate_binder — iterates through all Label components and counts those containing the input value  _provisional · code, git_
- **R1437** — test execution for HelloView UI structure → vaadin.validate_binder — test verifies presence of responsive layout component by querying for HorizontalLayout with 'hello-content' style  _provisional · code, git_
- **R1441** — priceMinFilter receives value 'abc' → vaadin.validate_binder — validation logic processes non-numeric price input and allows fallback behaviour  _provisional · code, git_
- **R1550** — test execution for AboutView TabSheet structure → vaadin.validate_binder — verifies that each tab's content component is an instance of VerticalLayout  _provisional · code_
- **R1551** — test execution for AboutView TabSheet content → vaadin.validate_binder — verifies that each VerticalLayout in the TabSheet has at least 2 components (minimum structure validation)  _provisional · code_
- **R1549** — AddProductDialog form submitted → vaadin.validate_binder — validates input fields before save  _provisional · comment_
- **R866** — HTML input contains bold tag and Safelist.simpleText() is used → sanitizes HTML allowing bold tags when simpleText safelist permits them  _provisional · code, git_

#### view_management

##### about_view

- **R1456** — user does not have admin role → vaadin.remove_layout_margin — removes all margins from note layout  _provisional · code_
- **R872** — test execution → ui.test_view_structure — verifies AboutView UI structure (TabSheet presence and tab count)  _provisional · code, comment, git_

###### edit_note

- **R1445** — admin edits the note → ui.push_update — changes are broadcast to all connected UIs via AppDataBroadcaster  _provisional · comment_

##### category_view

- **R911** — mock data mode → category.create_mock — creates three hardcoded Category instances (Books, Electronics, Garden) for demonstration purposes  _provisional · code, git_
- **R912** — DataSet.DATABASE does not equal currentDataSet → category.return_mock — returns mock categories (test/demo data)  _provisional · code, git_
- **R917** — data set is switched → form.populate_fields — logs data set switch event with category count to LOGGER  _provisional · code, git_
- **R982** — CategoryView constructor is invoked → initialises mock category data via createMockCategories()  _provisional · code, git_
- **R988** — CategoryView constructor is invoked → retrieves ProductDataService from AppDataCache via getProductDataService()  _provisional · code, git_
- **R1467** — CategoryView supports toggling between mock data and database data → ui.toggle_data_source — switches between mock data source and database data source for category display  _provisional · comment_

##### hello_view

- **R994** — HelloView constructor is invoked → ui.apply_custom_styles — applies custom CSS style names (hello-content, hello-form, hello-image) to layout components  _provisional · code, git_
- **R997** — button clicked with empty name input field → vaadin.render_grid — adds a Label component containing 'Stranger' to the UI  _provisional · code, git_
- **R1001** — HelloView constructor is invoked → ui.display_image — displays external image resource (images/image.png) from Brownville's Food Pantry for Deer  _provisional · code, git_
- **R1002** — HelloView constructor is invoked → ui.display_welcome_message — displays informational HTML label explaining the view's non-persistent demo nature and login requirements  _provisional · code, git_

##### product_view

- **R1000** — admin user clicks edit button after selecting a product in the grid → form.populate_fields — edit dialog pre-fills name, price, availability, and stock fields from the selected product  _provisional · code, git_
- **R1006** — UI initialisation → logs ui_init event with datasourceConfigured flag and current username  _provisional · code, git_
- **R1005** — UI initialisation → checks whether datasource is configured (dataSourceUrl is non-null and non-empty)  _provisional · code, git_
- **R1007** — UI initialisation runs during a normal request → avoids managing MDC in UI init to keep behaviour consistent with global UserIdMdcFilter that sets MDC userId/ts for each request  _provisional · code, git_
- **R1009** — currentDataSet equals DATABASE → jpa.query_repository — retrieves products from database via appDataCache  _provisional · code, git_
- **R1010** — broadcast event received AND UI instance is attached AND currentDataSet equals DATABASE → refreshes category combobox to reflect updated product/category data  _provisional · code, git_
- **R1011** — broadcast event received AND UI instance is attached AND currentDataSet equals DATABASE → applies active filters to refreshed product grid  _provisional · code, git_
- **R1012** — broadcast event received AND UI instance is attached AND currentDataSet equals DATABASE → logs product view refresh event with product count for observability  _provisional · code, git_
- **R1013** — user data change broadcast received and UI instance exists → ui.push_update — refreshes grid display to reflect broadcast changes  _provisional · code, git_
- **R1014** — user data change broadcast received and UI instance exists → logs user management view refresh event with user count  _provisional · code, git_
- **R1016** — broadcast event received indicating category or product data changed → vaadin.access_ui_thread — executes UI update in UI lock context via ui.access()  _provisional · code, git_
- **R1018** — user data change broadcast received → vaadin.access_ui_thread — executes grid refresh in UI lock context via ui.access()  _provisional · code, git_
- **R1022** — broadcast event received indicating category data changed AND currentDataSet equals DATABASE → logs category view refresh event with category count  _provisional · code, git_
- **R1030** — user logs in as ADMIN role and product was already selected before login → ui.edit_product_button_visibility — edit button becomes visible when admin login occurs with pre-existing product selection  _provisional · code, git_
- **R1463** — admin saves edited note → ui.push_update — changes are broadcast to all connected UIs via AppDataBroadcaster  _provisional · comment_
- **R1021** — broadcast event received indicating category data changed → ui.push_update — sends real-time category data update to connected client via UI push  _provisional · code, git_
- **R1464** — application login state changes (user logs in or out) → ui.push_update — event fired to notify listeners of authentication state transition  _provisional · comment_
- **R1034** — ProductView UI layout is rendered → the left side of the split panel contains a button bar (HorizontalLayout) for product operations  _provisional · code, git_
- **R1035** — ProductView UI layout is rendered → the left side of the split panel is a VerticalLayout containing both the Grid and button bar  _provisional · code, git_

##### user_management_view

- **R1033** — actor is the user being deleted → ui.disable_button — disables delete button and sets tooltip explaining self-deletion prevention  _provisional · code, git_

## utilities

### Behaviour

#### random

- **R1876** — Thread.sleep is interrupted during artificial delay → suppresses InterruptedException without propagating (continues execution)  _provisional · code, git_

### Implementation

#### data_return

- **R1872** — getAllCategoriesAndProducts is invoked → logs 'products_and_categories_fetch_all' at INFO level  _provisional · code, git_
- **R1877** — product and category lists retrieved from repositories → wraps each list in an unmodifiable defensive copy (Collections.unmodifiableList around new ArrayList)  _provisional · code, git_

#### entity

- **R1868** — comparing AbstractEntity with object of different class → jpa.reject_class_mismatch — returns false when compared object has different runtime class  _provisional · code, git_
- **R1870** — AbstractEntity with null id → jpa.fallback_to_super_equals — delegates to Object.equals when id is null  _provisional · code, git_
- **R1867** — comparing two AbstractEntity instances for equality → jpa.compare_entity_identity — compares entities by reference identity first, then by id field if non-null, falling back to super.equals  _provisional · code, git_
- **R1869** — AbstractEntity with non-null id → jpa.compare_by_id — delegates equality to id field comparison when id is non-null  _provisional · code, git_
- **R1871** — Availability enum requires string representation → enum.provide_string_representation — returns the enum's name field as its string representation  _provisional · code, git_

#### random

- **R1873** — random number generation for category count → generates category count as random.nextInt(max) + min (produces values in range [min, min+max))  _provisional · code, git_
- **R1874** — slow flag is true → introduces artificial latency by sleeping 10–20 milliseconds multiplied by count parameter  _provisional · code, git_
- **R1875** — slow flag is false → returns immediately without delay  _provisional · code, git_
- **R1878** — UserServiceImpl is instantiated → initializes Random instance for service use  _provisional · code, git_
- **R1879** — backend.mode configuration property equals "slow" → enables slow mode flag (sets slow field to true)  _provisional · code, git_

#### string

- **R1880** — input string is null → returns the literal string "null" when input is null  _provisional · code, git_
- **R1882** — trimmed string length exceeds 32 characters → truncates to first 32 characters and appends "..." ellipsis  _provisional · code, git_
- **R1883** — trimmed string length is 32 characters or less → returns the trimmed string unchanged  _provisional · code, git_
- **R1884** — preparing string value for logging → prevents log pollution from unexpected input (not proper input sanitization, quick defensive transformation for logging context)  _provisional · code, git_
- **R1886** — input string is not a valid decimal number → returns null when input cannot be parsed as a BigDecimal (catches NumberFormatException)  _provisional · code_
- **R1887** — input string is a valid decimal number with negative value → returns null when parsed BigDecimal is negative (signum < 0)  _provisional · code_
- **R1888** — input string is a valid decimal number with non-negative value → returns the parsed BigDecimal when value is zero or positive (signum >= 0)  _provisional · code_
- **R1893** — input string is empty or whitespace-only → returns null when input is empty or contains only whitespace  _provisional · code_
- **R1881** — input string has leading or trailing whitespace → trims whitespace before parsing  _provisional · code, git_
- **R1885** — input string is empty or whitespace-only → returns null when input is empty or contains only whitespace  _provisional · code, git_
- **R1890** — input string is not a valid integer → returns null when input cannot be parsed as an integer  _provisional · code_
- **R1891** — input string parses to a negative integer → returns null when parsed integer is negative  _provisional · code_
- **R1892** — input string parses to zero or a positive integer → returns the parsed integer when it is zero or positive  _provisional · code_
- **R1889** — input string is null → returns null when input is null  _provisional · code_

## Appendix — how this was generated

| parameter | value |
|---|---|
| generated | 2026-09-10T13:20:57+0100 |
| model | us.anthropic.claude-sonnet-4-5-20250929-v1:0 |
| sources | 57  (57×area) |
| consensus draws | k=3, temperature=0.7 |
| git history cap | 3 commits / function |
| held-out spec (leak scrub) | none |
| corpus | 4115 tuples → 2288 simplexes → 2042 requirements |

Exact command (reproducible):

```
anamnesis mine --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/AbstractEntity.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/Availability.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/Category.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/Draft.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/Message.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/MockDataGenerator.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/Product.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/User.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/data/DemoDataInitializer.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/repository/CategoryRepository.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/repository/DraftRepository.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/repository/MessageRepository.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/repository/ProductRepository.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/repository/UserRepository.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/MessageService.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/ProductDataService.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/UserService.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/AppDataCache.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/impl/MessageServiceImpl.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/impl/ProductDataServiceImpl.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/service/impl/UserServiceImpl.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/security/SecurityConfig.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/security/SecurityLog.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/security/UserIdentity.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/security/VaadinSessionSecurityContextHolder.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/logging/LoggingFilterConfig.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/logging/UserIdMdcFilter.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/AppUI.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/MainView.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/AppDataBroadcaster.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/ProductView.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/UserManagementView.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/CategoryView.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/HelloView.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/AboutView.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/AddCategoryDialog.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/AddProductDialog.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/DataSet.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/LoginChangeEvent.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/ui/view/LoginChangeListener.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/main/java/com/demo/application/util/SanitizationUtil.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ApplicationTests.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/MainViewTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/logging/UserIdMdcFilterTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/repository/AbstractJpaTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/repository/UserRepositoryTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/security/SecurityLogTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/security/VaadinSessionSecurityContextHolderTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/service/ProductDataServiceTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/service/UserServiceTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ui/view/AboutViewTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ui/view/CategoryViewTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ui/view/HelloViewTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ui/view/ProductViewFilterTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ui/view/ProductViewTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/ui/view/UserManagementViewTest.java --source area:/home/pcrane/projects/vaadin-demo-v8-sb2@src/test/java/com/demo/application/util/SanitizationUtilTest.java --consensus-k 3 --consensus-temp 0.7 --draft --git-max-commits 3 --model us.anthropic.claude-sonnet-4-5-20250929-v1:0 --out runs/vaadin_demo_v8 --seed-domain Vaadin 8 demo application with Spring Boot 2 — a product catalogue and user management web app with authentication, role-based access control, real-time push, and a draft/message system, built with Vaadin 8 UI components, Spring MVC, Spring Security, Spring Data JPA, and H2 --workers 16
```
