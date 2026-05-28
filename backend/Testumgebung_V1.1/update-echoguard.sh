#!/bin/bash

# Name des Docker Compose Service, den du aktualisieren willst
SERVICE_NAME="spring"

# GHCR Image
IMAGE="ghcr.io/cxyeat/echoguard:latest"

# Optional: Login, falls dein Image privat ist
# echo "<PAT_TOKEN>" | docker login ghcr.io -u "<GITHUB_USERNAME>" --password-stdin
echo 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 | docker login ghcr.io -u CxYeat --password-stdin
# Pull neues Image
echo "Pulling latest image: $IMAGE"
docker pull $IMAGE

#  Update nur den Spring Service
echo "Updating service: $SERVICE_NAME"
docker compose up -d $SERVICE_NAME

#  Optional: Cleanup alter Images
echo "Removing old images"
docker image prune -f
