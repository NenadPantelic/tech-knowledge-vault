import os
from dataclasses import dataclass
from dotenv import load_dotenv

# Load .env for local development.
# Existing environment variables take precedence.
load_dotenv()

KAFKA_BOOTSTRAP_SERVERS_CONF_VARIABLE = "KAFKA_BOOTSTRAP_SERVERS"
KAFKA_CONSUMER_TOPIC_CONF_VARIABLE = "KAFKA_ENRICHMENT_REQUEST_TOPIC"
KAFKA_PRODUCER_TOPIC_CONF_VARIABLE = "KAFKA_ENRICHMENT_RESULT_TOPIC"
KAFKA_CONSUMER_GROUP_CONF_VARIABLE = "KAFKA_CONSUMER_GROUP"
KAFKA_AUTO_OFFSET_RESET_CONF_VARIABLE = "KAFKA_AUTO_OFFSET_RESET"
KAFKA_CONSUMER_TIMEOUT_IN_SECS_CONF_VARIABLE = "KAFKA_CONSUMER_TIMEOUT_IN_SECS"

KAFKA_DEFAULT_TIMEOUT_IN_SECS = "5.0"

APP_NAME_CONF_VARIABLE = "APP_MAME"
DEFAULT_APP_NAME = "book-enrichment-service"

LOG_LEVEL_CONF_VARIABLE = "LOG_LEVEL"
DEFAULT_LOG_LEVEL = "INFO"

PORT_CONF_VARIABLE = "PORT"
DEFAULT_PORT = "5000"


def required_env(name: str) -> str:
    value = os.getenv(name)

    if not value:
        raise ValueError(f"Missing required environment variable: {name}")

    return value


def env_with_default(name: str, default_value: str) -> str:
    value = os.getenv(name)

    if not value:
        # print
        return default_value

    return value


@dataclass(frozen=True)
class Config:
    app_name: str
    log_level: str
    port: int

    kafka_bootstrap_servers: list[str]
    kafka_book_enrichment_request_topic: str
    kafka_book_enrichment_result_topic: str
    kafka_consumer_group: str
    kafka_auto_offset_reset: str
    kafka_consumer_timeout_in_secs: float


config = Config(
    app_name=os.getenv(APP_NAME_CONF_VARIABLE, DEFAULT_APP_NAME),
    log_level=os.getenv(LOG_LEVEL_CONF_VARIABLE, DEFAULT_LOG_LEVEL),
    port=int(os.getenv(PORT_CONF_VARIABLE, DEFAULT_PORT)),

    kafka_bootstrap_servers=[s.strip() for s in required_env(KAFKA_BOOTSTRAP_SERVERS_CONF_VARIABLE).split(",")],

    kafka_book_enrichment_request_topic=required_env(
        KAFKA_CONSUMER_TOPIC_CONF_VARIABLE
    ),

    kafka_book_enrichment_result_topic=required_env(
        KAFKA_PRODUCER_TOPIC_CONF_VARIABLE
    ),

    kafka_consumer_group=required_env(
        KAFKA_CONSUMER_GROUP_CONF_VARIABLE
    ),
    kafka_auto_offset_reset=required_env(
        KAFKA_AUTO_OFFSET_RESET_CONF_VARIABLE
    ),
    kafka_consumer_timeout_in_secs=float(env_with_default(
        KAFKA_CONSUMER_TIMEOUT_IN_SECS_CONF_VARIABLE, KAFKA_DEFAULT_TIMEOUT_IN_SECS)
    )
)
