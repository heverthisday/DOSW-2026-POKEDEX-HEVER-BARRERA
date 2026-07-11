# Requirements Analysis — Pokédex API

**TECH CUP · Software Development and Operations**
Project: Pokédex API | DOSW 2026

---

## FR-001 — Register user

| Code | FR-001 |
|---|---|
| **Name** | Register user |

| Field | Detail |
|---|---|
| **Description** | Allows a visitor to create a trainer account in the system, assigning the default TRAINER role. |
| **How it will be executed** | `POST /api/v1/auth/register` with email, username and password in the body. |
| **Main actor** | GUEST (unauthenticated) |
| **Preconditions** | The email must not already exist in the system. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| email | User's email | String | Valid email format, unique in the system | Yes |
| username | Username | String | 3 to 50 characters | Yes |
| password | Plain text password | String | Minimum 8 characters | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| token | Signed JWT to authenticate future requests | String | Expires in 24 hours | Yes |
| tokenType | Token type | String | Always "Bearer" | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | GUEST | Submits email, username and password | — |
| 2 | System | Validates that the email does not already exist | If it exists, see alternate flow |
| 3 | System | Hashes the password with BCrypt | — |
| 4 | System | Saves the user with the TRAINER role | — |
| 5 | System | Generates and returns a JWT | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The email is already registered | Returns 409 DUPLICATE |
| A2 | System | Data does not meet validations (invalid email, short password) | Returns 400 VALIDATION_ERROR |

| **Notes and comments** | Google login (OAuth2) is designed but pending real Google Cloud credentials. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-01 | The email is unique across the whole system. |
| BR-02 | Every new user is created with the TRAINER role; the ADMIN role is assigned manually. |

---

## FR-002 — Log in

| Code | FR-002 |
|---|---|
| **Name** | Log in |

| Field | Detail |
|---|---|
| **Description** | Authenticates an existing user with email and password, returning a valid JWT. |
| **How it will be executed** | `POST /api/v1/auth/login` with email and password in the body. |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The user must exist and be enabled (enabled = true). |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| email | User's email | String | Valid email format | Yes |
| password | Plain text password | String | — | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| token | Signed JWT, includes the user's role | String | Expires in 24 hours | Yes |
| tokenType | Token type | String | Always "Bearer" | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Submits email and password | — |
| 2 | System | Looks up the user by email | If not found, see alternate flow |
| 3 | System | Compares the password against the stored hash | If it doesn't match, see alternate flow |
| 4 | System | Generates and returns a JWT with the current role | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | Email not found or password incorrect | Returns 400 INVALID_CREDENTIALS (generic message, does not reveal which field failed) |

| **Notes and comments** | The role inside the JWT is recalculated on every login; if the role changed in the database, the user must log in again to get an updated token. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-03 | The error message does not distinguish between "email doesn't exist" and "wrong password", for security. |

---

## FR-003 — List Pokémon

| Code | FR-003 |
|---|---|
| **Name** | List Pokémon |

| Field | Detail |
|---|---|
| **Description** | Returns the Pokémon catalog in paginated form, with public access. |
| **How it will be executed** | `GET /api/v1/pokemon?page={n}&size={n}` |
| **Main actor** | GUEST / TRAINER / ADMIN |
| **Preconditions** | None. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| page | Page number | Integer | Defaults to 0 | No |
| size | Page size | Integer | Defaults to 20 | No |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| content | List of Pokémon in the current page | Array | Includes types, region and stats | Yes |
| totalElements | Total Pokémon in the catalog | Integer | — | Yes |
| totalPages | Total pages available | Integer | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests the listing, with or without pagination parameters | — |
| 2 | System | Queries the catalog in PostgreSQL | — |
| 3 | System | Returns the requested page | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | No Pokémon registered yet | Returns an empty page (200 OK) |

| **Notes and comments** | Public endpoint, does not require a token. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-04 | The listing is publicly accessible, no authentication required. |

---

## FR-004 — Get Pokémon by ID

| Code | FR-004 |
|---|---|
| **Name** | Get Pokémon by ID |

| Field | Detail |
|---|---|
| **Description** | Returns the full detail of a Pokémon (types, region, combat stats) and records a view for statistics purposes. |
| **How it will be executed** | `GET /api/v1/pokemon/{id}` |
| **Main actor** | GUEST / TRAINER / ADMIN |
| **Preconditions** | The Pokémon must exist. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| id | Pokémon identifier | Long (path variable) | Must exist in the database | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Full Pokémon | Data, types, region and stats | Object | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests the detail by ID | — |
| 2 | System | Looks up the Pokémon in PostgreSQL | If not found, see alternate flow |
| 3 | System | Records a view in MongoDB (best-effort) | If Mongo fails, it does not interrupt the response |
| 4 | System | Returns the full detail | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The Pokémon does not exist | Returns 404 NOT_FOUND |

| **Notes and comments** | Recording views in MongoDB never blocks or fails the main response, even if Mongo is down. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-05 | Every detail query increments that Pokémon's view counter in MongoDB. |

---

## FR-005 — Create Pokémon

| Code | FR-005 |
|---|---|
| **Name** | Create Pokémon |

| Field | Detail |
|---|---|
| **Description** | Allows an administrator to add a new Pokémon to the catalog, with its region, types and combat stats. |
| **How it will be executed** | `POST /api/v1/pokemon` (requires a token with the ADMIN role) |
| **Main actor** | ADMIN |
| **Preconditions** | The national number must not already exist; the region and types must exist in the catalog. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| nationalNumber | National Pokédex number | Integer | Unique, greater than 0 | Yes |
| name | Pokémon name | String | Maximum 100 characters | Yes |
| description | Description | String | — | No |
| imageUrl | Image URL | String | — | Yes |
| types | Pokémon types | Array of String | 1 to 2 types, must exist in the catalog | Yes |
| regionId | Region of origin | Long | Must exist in the catalog | Yes |
| generation | Generation | Integer | Greater than or equal to 1 | Yes |
| stats | Combat stats | Object | hp, attack, defense, specialAttack, specialDefense, speed | No |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Created Pokémon | Full data with assigned ID | Object | — | Yes |
| Location | URL of the created resource | HTTP Header | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | ADMIN | Submits the new Pokémon's data | — |
| 2 | System | Validates the national number does not exist | If it exists, see alternate flow |
| 3 | System | Resolves the region by ID | If not found, see alternate flow |
| 4 | System | Resolves the types by name | If any is missing, see alternate flow |
| 5 | System | Saves the Pokémon and its stats | — |
| 6 | System | Returns the created Pokémon with code 201 | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The national number already exists | Returns 409 DUPLICATE |
| A2 | System | The region does not exist | Returns 404 NOT_FOUND |
| A3 | System | A type does not exist in the catalog | Returns 400 INVALID_TYPE |
| A4 | System | The user does not have the ADMIN role | Returns 403 FORBIDDEN |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-06 | Only users with the ADMIN role can create Pokémon. |
| BR-07 | The national number is unique across the whole catalog. |
| BR-08 | A Pokémon can have a maximum of 2 types. |

---

## FR-006 — Update Pokémon

| Code | FR-006 |
|---|---|
| **Name** | Update Pokémon |

| Field | Detail |
|---|---|
| **Description** | Allows an administrator to modify the data of an existing Pokémon. |
| **How it will be executed** | `PUT /api/v1/pokemon/{id}` (requires a token with the ADMIN role) |
| **Main actor** | ADMIN |
| **Preconditions** | The Pokémon must exist. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| id | Pokémon identifier | Long (path variable) | Must exist | Yes |
| (same fields as FR-005) | Updated data | — | Same rules as creation | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Updated Pokémon | Full updated data | Object | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | ADMIN | Submits the ID and the updated data | — |
| 2 | System | Validates the Pokémon exists | If not found, see alternate flow |
| 3 | System | Replaces region, types and stats | — |
| 4 | System | Returns the updated Pokémon | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The Pokémon does not exist | Returns 404 NOT_FOUND |
| A2 | System | The user does not have the ADMIN role | Returns 403 FORBIDDEN |

| **Notes and comments** | Previous stats are fully replaced, not merged with the new ones. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-09 | Only users with the ADMIN role can update Pokémon. |

---

## FR-007 — Delete Pokémon

| Code | FR-007 |
|---|---|
| **Name** | Delete Pokémon |

| Field | Detail |
|---|---|
| **Description** | Allows an administrator to delete a Pokémon from the catalog. |
| **How it will be executed** | `DELETE /api/v1/pokemon/{id}` (requires a token with the ADMIN role) |
| **Main actor** | ADMIN |
| **Preconditions** | The Pokémon must exist. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| id | Pokémon identifier | Long (path variable) | Must exist | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| — | No content | — | Code 204 | — |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | ADMIN | Requests to delete the Pokémon by ID | — |
| 2 | System | Validates the Pokémon exists | If not found, see alternate flow |
| 3 | System | Deletes the Pokémon and its relations (types, stats) | — |
| 4 | System | Returns 204 with no content | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The Pokémon does not exist | Returns 404 NOT_FOUND |
| A2 | System | The user does not have the ADMIN role | Returns 403 FORBIDDEN |

| **Notes and comments** | The deletion is physical (hard delete), not logical. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-10 | Only users with the ADMIN role can delete Pokémon. |

---

## FR-008 — Create Pokémon team

| Code | FR-008 |
|---|---|
| **Name** | Create Pokémon team |

| Field | Detail |
|---|---|
| **Description** | Allows an authenticated trainer to create a team of up to 6 Pokémon. |
| **How it will be executed** | `POST /api/v1/teams` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The included Pokémon must exist in the catalog. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| name | Team name | String | Maximum 100 characters | Yes |
| pokemonIds | IDs of the Pokémon in the team | Array of Long | Between 1 and 6 items | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Created team | Team data with its full Pokémon | Object | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Submits the name and the list of Pokémon IDs | — |
| 2 | System | Validates the team has between 1 and 6 Pokémon | If it doesn't comply, see alternate flow |
| 3 | System | Associates the team with the authenticated user | — |
| 4 | System | Saves the team | — |
| 5 | System | Records a "pick" for each Pokémon in MongoDB (best-effort) | — |
| 6 | System | Returns the created team with code 201 | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The team has no Pokémon | Returns 400 EMPTY_TEAM |
| A2 | System | The team has more than 6 Pokémon | Returns 400 TEAM_SIZE_EXCEEDED |

| **Notes and comments** | The team is associated with the user who made the request (obtained from the JWT); it cannot be created on behalf of another user. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-11 | A team must have between 1 and 6 Pokémon. |
| BR-12 | Each Pokémon included in a team adds a "pick" to the global statistics. |

---

## FR-009 — List own teams

| Code | FR-009 |
|---|---|
| **Name** | List own teams |

| Field | Detail |
|---|---|
| **Description** | Returns all teams created by the authenticated user. |
| **How it will be executed** | `GET /api/v1/teams` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The user must be authenticated. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| — | None, the user is taken from the token | — | — | — |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| List of teams | User's teams with their Pokémon | Array | Own teams only | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests their teams | — |
| 2 | System | Identifies the user from the JWT | — |
| 3 | System | Queries the teams associated with that user | — |
| 4 | System | Returns the list | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The user has no teams | Returns an empty list (200 OK) |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-13 | A user can only see their own teams, never those of others. |

---

## FR-010 — Get team by ID

| Code | FR-010 |
|---|---|
| **Name** | Get team by ID |

| Field | Detail |
|---|---|
| **Description** | Returns the detail of a specific team, as long as it belongs to the authenticated user. |
| **How it will be executed** | `GET /api/v1/teams/{id}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The team must exist and belong to the authenticated user. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| id | Team identifier | Long (path variable) | Must exist | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Full team | Team data and its Pokémon | Object | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests the team by ID | — |
| 2 | System | Looks up the team | If not found, see alternate flow |
| 3 | System | Validates it belongs to the authenticated user | If not, see alternate flow |
| 4 | System | Returns the detail | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The team does not exist | Returns 404 NOT_FOUND |
| A2 | System | The team belongs to another user | Returns 403 FORBIDDEN |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-14 | A user cannot view other users' teams (ownership). |

---

## FR-011 — Update team

| Code | FR-011 |
|---|---|
| **Name** | Update team |

| Field | Detail |
|---|---|
| **Description** | Allows modifying the name and/or the Pokémon of an owned team. |
| **How it will be executed** | `PUT /api/v1/teams/{id}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The team must exist and belong to the authenticated user. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| id | Team identifier | Long (path variable) | Must exist and belong to the user | Yes |
| name | Updated name | String | Maximum 100 characters | Yes |
| pokemonIds | Updated Pokémon IDs | Array of Long | Between 1 and 6 items | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Updated team | Full updated data | Object | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Submits the ID and the new data | — |
| 2 | System | Validates existence and ownership of the team | If it fails, see alternate flow |
| 3 | System | Validates the team size (1 to 6) | If it fails, see alternate flow |
| 4 | System | Saves the changes | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The team does not exist | Returns 404 NOT_FOUND |
| A2 | System | The team belongs to another user | Returns 403 FORBIDDEN |
| A3 | System | The updated team does not meet the allowed size | Returns 400 |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-15 | Only the team's owner can update it. |

---

## FR-012 — Delete team

| Code | FR-012 |
|---|---|
| **Name** | Delete team |

| Field | Detail |
|---|---|
| **Description** | Allows deleting an owned team. |
| **How it will be executed** | `DELETE /api/v1/teams/{id}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The team must exist and belong to the authenticated user. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| id | Team identifier | Long (path variable) | Must exist and belong to the user | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| — | No content | — | Code 204 | — |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests to delete the team by ID | — |
| 2 | System | Validates existence and ownership | If it fails, see alternate flow |
| 3 | System | Deletes the team | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The team does not exist | Returns 404 NOT_FOUND |
| A2 | System | The team belongs to another user | Returns 403 FORBIDDEN |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-16 | Only the team's owner can delete it. |

---

## FR-013 — Add Pokémon to favorites

| Code | FR-013 |
|---|---|
| **Name** | Add Pokémon to favorites |

| Field | Detail |
|---|---|
| **Description** | Allows a trainer to mark a Pokémon as favorite. |
| **How it will be executed** | `POST /api/v1/favorites/{pokemonId}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The Pokémon must exist; it must not already be a favorite of the user. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| pokemonId | Pokémon identifier | Long (path variable) | Must exist | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| — | No content | — | Code 201 | — |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests to mark the Pokémon as favorite | — |
| 2 | System | Validates the Pokémon exists | If not found, see alternate flow |
| 3 | System | Validates it is not already a favorite | If it already is, see alternate flow |
| 4 | System | Saves the user-Pokémon relation | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The Pokémon does not exist | Returns 404 NOT_FOUND |
| A2 | System | The Pokémon is already a favorite of the user | Returns 409 DUPLICATE |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-17 | A Pokémon cannot be marked as favorite twice for the same user. |

---

## FR-014 — Remove Pokémon from favorites

| Code | FR-014 |
|---|---|
| **Name** | Remove Pokémon from favorites |

| Field | Detail |
|---|---|
| **Description** | Allows a trainer to remove a Pokémon from their favorites list. |
| **How it will be executed** | `DELETE /api/v1/favorites/{pokemonId}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The Pokémon must currently be a favorite of the user. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| pokemonId | Pokémon identifier | Long (path variable) | Must be a current favorite | Yes |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| — | No content | — | Code 204 | — |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests to remove the Pokémon from favorites | — |
| 2 | System | Validates it is currently a favorite | If not, see alternate flow |
| 3 | System | Deletes the user-Pokémon relation | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The Pokémon was not a favorite | Returns 404 NOT_FOUND |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-18 | Only own favorites can be removed. |

---

## FR-015 — List favorites

| Code | FR-015 |
|---|---|
| **Name** | List favorites |

| Field | Detail |
|---|---|
| **Description** | Returns all Pokémon marked as favorites by the authenticated user. |
| **How it will be executed** | `GET /api/v1/favorites` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The user must be authenticated. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| — | None, the user is taken from the token | — | — | — |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| List of favorite Pokémon | Full Pokémon marked as favorites | Array | — | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests their list of favorites | — |
| 2 | System | Identifies the user from the JWT | — |
| 3 | System | Queries the associated favorites | — |
| 4 | System | Returns the list with full data for each Pokémon | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | The user has no favorites | Returns an empty list (200 OK) |

| **Notes and comments** | — |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-19 | A user can only see their own favorites. |

---

## FR-016 — Get most viewed Pokémon

| Code | FR-016 |
|---|---|
| **Name** | Get most viewed Pokémon |

| Field | Detail |
|---|---|
| **Description** | Returns a ranking of the most consulted Pokémon, calculated from MongoDB records. |
| **How it will be executed** | `GET /api/v1/stats/most-viewed?limit={n}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The user must be authenticated. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| limit | Number of results to return | Integer | Defaults to 10 | No |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Ranking | List ordered by view count, descending | Array | pokemonId, pokemonName, viewCount | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests the views ranking | — |
| 2 | System | Queries the `pokemon_views` collection in MongoDB, sorted descending | — |
| 3 | System | Returns the first `limit` results | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | No views recorded yet | Returns an empty list (200 OK) |

| **Notes and comments** | Views are generated automatically every time FR-004 (get Pokémon by ID) is executed. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-20 | Statistics are calculated in real time over MongoDB, not pre-computed. |

---

## FR-017 — Get most picked Pokémon in teams

| Code | FR-017 |
|---|---|
| **Name** | Get most picked Pokémon in teams |

| Field | Detail |
|---|---|
| **Description** | Returns a ranking of the Pokémon most frequently included in teams across all trainers. |
| **How it will be executed** | `GET /api/v1/stats/most-picked?limit={n}` (requires a token) |
| **Main actor** | TRAINER / ADMIN |
| **Preconditions** | The user must be authenticated. |

**Input data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| limit | Number of results to return | Integer | Defaults to 10 | No |

**Output data**

| Name | Description | Field type | Rules / Application | Mandatory |
|---|---|---|---|---|
| Ranking | List ordered by pick count, descending | Array | pokemonId, pokemonName, timesPicked | Yes |

**Basic flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| 1 | User | Requests the picks ranking | — |
| 2 | System | Queries the `team_stats` collection in MongoDB, sorted descending | — |
| 3 | System | Returns the first `limit` results | — |

**Alternate flow**

| Step | Actor | Description | Exceptions |
|---|---|---|---|
| A1 | System | No picks recorded yet | Returns an empty list (200 OK) |

| **Notes and comments** | Picks are generated automatically every time FR-008 (create team) is executed, one per included Pokémon. |
|---|---|

**Attachments**
- Prototypes

**Business rules**

| No. | Description |
|---|---|
| BR-21 | The same team does not double-count a Pokémon's pick even if it is edited multiple times with the same Pokémon. |

---

## Abbreviations

| Abbreviation | Meaning |
|---|---|
| FR | Functional Requirement |
| BR | Business Rule |
| API | Application Programming Interface |
| JWT | JSON Web Token |
| CRUD | Create, Read, Update, Delete |
| DTO | Data Transfer Object |

## Revision history

| Prepared by | Approved by | Date | Description and Justification of Changes |
|---|---|---|---|
| DOSW Team | | 07/10/2026 | Initial version of the document — 17 functional requirements covering Auth, Pokémon, Teams, Favorites and Stats. |
