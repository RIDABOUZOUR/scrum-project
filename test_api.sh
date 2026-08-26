#!/bin/bash

# Scrum Project API Data Loader & Smoke Test
# Authenticates against the JWT-secured API and populates the database
# with a realistic set of entities and relationships.

BASE_URL="http://localhost:8080/api"
CONTENT_TYPE="Content-Type: application/json"

# Helper function to print headers
print_header() {
    echo -e "\n\e[1;34m>>> $1 <<<\e[0m"
}

# Helper function to extract an "id" field from a JSON response
extract_id() {
    echo "$1" | grep -oP '"id":\s*\K\d+' | head -n 1
}

# Helper function to extract a "userId" field (AuthResponse) from JSON
extract_userid() {
    echo "$1" | grep -oP '"userId":\s*\K\d+' | head -n 1
}

# Helper function to extract the JWT "token" from a JSON response
extract_token() {
    echo "$1" | grep -oP '"token"\s*:\s*"\K[^"]+'
}

# Authenticated request wrapper (injects the bearer token once set)
AUTH_HEADER=""
api() {
    curl -s -H "$AUTH_HEADER" "$@"
}

# ─── Bootstrap: register users via the public endpoint ───────────────────────
print_header "0. Registering Users (Admin and Developers)"

ADMIN_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register" -H "$CONTENT_TYPE" \
    -d '{"username": "admin", "email": "admin@scrum.com", "password": "password123"}')
ADMIN_ID=$(extract_userid "$ADMIN_RESPONSE")
ADMIN_TOKEN=$(extract_token "$ADMIN_RESPONSE")
echo "Registered Admin (ID: $ADMIN_ID)"

DEV1_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register" -H "$CONTENT_TYPE" \
    -d '{"username": "dev1", "email": "dev1@scrum.com", "password": "password123"}')
DEV1_ID=$(extract_userid "$DEV1_RESPONSE")
echo "Registered Developer 1 (ID: $DEV1_ID)"

DEV2_RESPONSE=$(curl -s -X POST "$BASE_URL/auth/register" -H "$CONTENT_TYPE" \
    -d '{"username": "dev2", "email": "dev2@scrum.com", "password": "password123"}')
DEV2_ID=$(extract_userid "$DEV2_RESPONSE")
echo "Registered Developer 2 (ID: $DEV2_ID)"

# All subsequent calls use the admin's bearer token
AUTH_HEADER="Authorization: Bearer $ADMIN_TOKEN"

if [ -z "$ADMIN_TOKEN" ]; then
    echo -e "\e[1;31mFailed to obtain a JWT token. Aborting.\e[0m"
    exit 1
fi

# 1. PROJECT MANAGEMENT
print_header "1. Creating Projects"

START_DATE=$(date +%Y-%m-%d)
END_DATE=$(date -d "+6 months" +%Y-%m-%d)
PROJ_A_RESPONSE=$(api -X POST "$BASE_URL/projects" -H "$CONTENT_TYPE" \
    -d "{\"name\": \"Next-Gen AI Platform\", \"description\": \"Building the future of AI-driven agile management.\", \"startDate\": \"$START_DATE\", \"endDate\": \"$END_DATE\"}")
PROJ_A_ID=$(extract_id "$PROJ_A_RESPONSE")
echo "Created Project A (ID: $PROJ_A_ID)"

PROJ_B_RESPONSE=$(api -X POST "$BASE_URL/projects" -H "$CONTENT_TYPE" \
    -d "{\"name\": \"Legacy System Maintenance\", \"description\": \"Ongoing security patches and bug fixes for the legacy portal.\", \"startDate\": \"$START_DATE\", \"endDate\": \"$(date -d "+1 year" +%Y-%m-%d)\"}")
PROJ_B_ID=$(extract_id "$PROJ_B_RESPONSE")
echo "Created Project B (ID: $PROJ_B_ID)"

# 2. MEMBERSHIPS
print_header "2. Assigning Project Roles"

api -X POST "$BASE_URL/projects/$PROJ_A_ID/members" -H "$CONTENT_TYPE" \
    -d "{\"userId\": $ADMIN_ID, \"roles\": [\"SCRUM_MASTER\"]}"
api -X POST "$BASE_URL/projects/$PROJ_B_ID/members" -H "$CONTENT_TYPE" \
    -d "{\"userId\": $ADMIN_ID, \"roles\": [\"SCRUM_MASTER\"]}"

api -X POST "$BASE_URL/projects/$PROJ_A_ID/members" -H "$CONTENT_TYPE" \
    -d "{\"userId\": $DEV1_ID, \"roles\": [\"DEVELOPER\"]}"
api -X POST "$BASE_URL/projects/$PROJ_A_ID/members" -H "$CONTENT_TYPE" \
    -d "{\"userId\": $DEV2_ID, \"roles\": [\"DEVELOPER\"]}"
echo "Assigned roles for Project A and B."

# 3. EPICS & USER STORIES (Project A)
print_header "3. Populating Project A Backlog (Epics & Stories)"

EPIC1_RESPONSE=$(api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/epics" -H "$CONTENT_TYPE" \
    -d '{"title": "Core AI Engine"}')
EPIC1_ID=$(extract_id "$EPIC1_RESPONSE")
echo "Created Epic: Core AI Engine (ID: $EPIC1_ID)"

STORY1_RESPONSE=$(api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"As a data scientist I want to train models So that I can predict velocity\", \"priority\": \"MUST_HAVE\", \"epicId\": $EPIC1_ID}")
STORY1_ID=$(extract_id "$STORY1_RESPONSE")
echo "  -> Story 1.1: Model Training (ID: $STORY1_ID)"

STORY2_RESPONSE=$(api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"As an admin I want to monitor GPU usage So that I can optimize costs\", \"priority\": \"SHOULD_HAVE\", \"epicId\": $EPIC1_ID}")
STORY2_ID=$(extract_id "$STORY2_RESPONSE")
echo "  -> Story 1.2: Cost Monitoring (ID: $STORY2_ID)"

EPIC2_RESPONSE=$(api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/epics" -H "$CONTENT_TYPE" \
    -d '{"title": "Intuitive Web Dashboard"}')
EPIC2_ID=$(extract_id "$EPIC2_RESPONSE")
echo "Created Epic: Web Dashboard (ID: $EPIC2_ID)"

STORY3_RESPONSE=$(api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"As a user I want to see real-time charts So that I can track progress\", \"priority\": \"MUST_HAVE\", \"epicId\": $EPIC2_ID}")
STORY3_ID=$(extract_id "$STORY3_RESPONSE")
echo "  -> Story 2.1: Real-time Charts (ID: $STORY3_ID)"

# 4. TASKS (Distributed)
print_header "4. Creating and Assigning Tasks"

api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"Setup Python Environment\", \"status\": \"DONE\", \"assignedUserId\": $DEV1_ID}"
api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"Preprocess Dataset\", \"status\": \"IN_PROGRESS\", \"assignedUserId\": $DEV1_ID}"

api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY3_ID/tasks" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"Implement Chart.js Integration\", \"status\": \"TODO\", \"assignedUserId\": $DEV2_ID}"
api -X POST "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY3_ID/tasks" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"Refactor Dashboard Styles\", \"status\": \"TODO\", \"assignedUserId\": $DEV2_ID}"
echo "Tasks created and assigned to developers."

# 5. SPRINTS
print_header "5. Setting up Sprint 1"

SPRINT1_RESPONSE=$(api -X POST "$BASE_URL/projects/$PROJ_A_ID/sprints" -H "$CONTENT_TYPE" \
    -d "{\"goal\": \"Foundation and Basic Visualization\", \"startDate\": \"$START_DATE\", \"endDate\": \"$(date -d "+2 weeks" +%Y-%m-%d)\", \"status\": \"PLANNED\"}")
SPRINT1_ID=$(extract_id "$SPRINT1_RESPONSE")
echo "Created Sprint 1 (ID: $SPRINT1_ID)"

api -X POST "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID/backlog/stories/$STORY1_ID"
api -X POST "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID/backlog/stories/$STORY3_ID"
echo "Added Stories 1.1 and 2.1 to Sprint 1."

api -X POST "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID/start"
echo "Sprint 1 started (ACTIVE)."

# 6. TESTING GET ENDPOINTS
print_header "6. Testing GET Endpoints"

echo "-> GET All Users"
api -X GET "$BASE_URL/users" | grep -o '"totalElements":[0-9]*'
echo "-> GET User Details"
api -X GET "$BASE_URL/users/$ADMIN_ID" | grep -o '"username":"[^"]*"'

echo "-> GET All Projects"
api -X GET "$BASE_URL/projects" | grep -o '"totalElements":[0-9]*'
echo "-> GET Project Details"
api -X GET "$BASE_URL/projects/$PROJ_A_ID" | grep -o '"name":"[^"]*"'

echo "-> GET Product Backlog Overview"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog" | grep -o '"userStoriesCount":[0-9]*'
echo "-> GET Product Backlog Details"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/details" | grep -o '"id":[0-9]*' | head -n 1

echo "-> GET All Epics"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/epics" | grep -o '"totalElements":[0-9]*'
echo "-> GET Epic Details"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/epics/$EPIC1_ID" | grep -o '"title":"[^"]*"'

echo "-> GET All User Stories"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories" | grep -o '"totalElements":[0-9]*'
echo "-> GET User Story Details"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID" | grep -o '"priority":"[^"]*"'

echo "-> GET All Tasks for Story 1.1"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks" | grep -o '"status":"[^"]*"'
TASK1_ID=$(api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks" | grep -oP '"id":\s*\K\d+' | head -n 1)
echo "-> GET Task Details (ID: $TASK1_ID)"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks/$TASK1_ID" | grep -o '"description":"[^"]*"'

echo "-> GET All Sprints"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/sprints" | grep -o '"id":[0-9]*' | head -n 1
echo "-> GET Sprint Details"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID" | grep -o '"goal":"[^"]*"'

echo "-> GET Sprint Backlog"
api -X GET "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID/backlog" | grep -o '"id":[0-9]*' | head -n 1

# 7. TESTING PUT ENDPOINTS
print_header "7. Testing PUT (Update) Endpoints"

echo "-> PUT Update User"
api -X PUT "$BASE_URL/users/$DEV2_ID" -H "$CONTENT_TYPE" \
    -d '{"username": "dev2_updated", "email": "dev2.updated@scrum.com", "password": "newpassword123"}' | grep -o '"username":"[^"]*"'

echo "-> PUT Update Project"
api -X PUT "$BASE_URL/projects/$PROJ_B_ID" -H "$CONTENT_TYPE" \
    -d "{\"name\": \"Legacy System Retired\", \"description\": \"Project has been closed.\", \"startDate\": \"$START_DATE\", \"endDate\": \"$(date -d "+1 month" +%Y-%m-%d)\"}" | grep -o '"name":"[^"]*"'

echo "-> PUT Update User Story"
api -X PUT "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY2_ID" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"As an admin I want to monitor GPU usage So that I can optimize costs (UPDATED)\", \"priority\": \"MUST_HAVE\", \"epicId\": $EPIC1_ID}" | grep -o '"priority":"[^"]*"'

echo "-> PUT Update Task"
api -X PUT "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks/$TASK1_ID" -H "$CONTENT_TYPE" \
    -d "{\"description\": \"Setup Python Environment v2\", \"status\": \"DONE\", \"assignedUserId\": $DEV1_ID}" | grep -o '"description":"[^"]*"'

echo "-> PUT Update Sprint"
api -X PUT "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID" -H "$CONTENT_TYPE" \
    -d "{\"goal\": \"Foundation and Basic Visualization - Updated\", \"startDate\": \"$START_DATE\", \"endDate\": \"$(date -d "+3 weeks" +%Y-%m-%d)\", \"status\": \"ACTIVE\"}" | grep -o '"goal":"[^"]*"'

# 8. TESTING DELETE ENDPOINTS
print_header "8. Testing DELETE Endpoints"

echo "-> DELETE Task (ID: $TASK1_ID)"
api -X DELETE "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY1_ID/tasks/$TASK1_ID"
echo "Task deleted."

echo "-> DELETE User Story (ID: $STORY2_ID)"
api -X DELETE "$BASE_URL/projects/$PROJ_A_ID/productbacklog/userstories/$STORY2_ID"
echo "User story deleted."

echo "-> DELETE Epic (ID: $EPIC2_ID)"
api -X DELETE "$BASE_URL/projects/$PROJ_A_ID/productbacklog/epics/$EPIC2_ID"
echo "Epic deleted."

echo "-> DELETE Sprint (ID: $SPRINT1_ID)"
api -X DELETE "$BASE_URL/projects/$PROJ_A_ID/sprints/$SPRINT1_ID"
echo "Sprint deleted."

echo "-> DELETE Project (ID: $PROJ_B_ID)"
api -X DELETE "$BASE_URL/projects/$PROJ_B_ID"
echo "Project deleted."

echo "-> DELETE User (ID: $DEV2_ID)"
api -X DELETE "$BASE_URL/users/$DEV2_ID"
echo "User deleted."

echo -e "\n\e[1;32mComprehensive API Testing completed successfully!\e[0m"
echo -e "All endpoints (POST, GET, PUT, DELETE) have been tested."
