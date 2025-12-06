#!/bin/bash
# Netflix Clone Backend - Kafka Topics Initialization Script
# This script creates all required Kafka topics for the microservices platform

KAFKA_BROKER="${KAFKA_BROKER:-localhost:9092}"
PARTITIONS="${PARTITIONS:-3}"
REPLICATION_FACTOR="${REPLICATION_FACTOR:-1}"

echo "Initializing Kafka topics..."
echo "Broker: $KAFKA_BROKER"
echo "Partitions: $PARTITIONS"
echo "Replication Factor: $REPLICATION_FACTOR"

# Wait for Kafka to be ready
echo "Waiting for Kafka to be ready..."
until kafka-topics.sh --bootstrap-server "$KAFKA_BROKER" --list > /dev/null 2>&1; do
    echo "Kafka not ready yet, waiting..."
    sleep 5
done
echo "Kafka is ready!"

# Function to create topic if it doesn't exist
create_topic() {
    local topic_name=$1
    local partitions=${2:-$PARTITIONS}
    
    if kafka-topics.sh --bootstrap-server "$KAFKA_BROKER" --list | grep -q "^${topic_name}$"; then
        echo "Topic '$topic_name' already exists, skipping..."
    else
        echo "Creating topic '$topic_name' with $partitions partitions..."
        kafka-topics.sh --bootstrap-server "$KAFKA_BROKER" \
            --create \
            --topic "$topic_name" \
            --partitions "$partitions" \
            --replication-factor "$REPLICATION_FACTOR"
        echo "Topic '$topic_name' created successfully"
    fi
}

# Video Catalog Service topics (Requirements: 5.5)
create_topic "video.metadata.events" 3

# Video Processing Service topics (Requirements: 6.2, 6.6)
create_topic "video.upload.events" 3
create_topic "video.processed.events" 3

# Streaming/Analytics Service topics (Requirements: 11.1)
create_topic "viewing.events" 6

# Subscription Service topics (Requirements: 10.3)
create_topic "subscription.events" 3

# Notification Service topics (Requirements: 12.1)
create_topic "notification.events" 3

echo ""
echo "Listing all topics:"
kafka-topics.sh --bootstrap-server "$KAFKA_BROKER" --list

echo ""
echo "Kafka topics initialization completed successfully!"
