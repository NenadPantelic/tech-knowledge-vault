from dataclasses import dataclass


@dataclass
class EnrichmentRequest:
    key: str


@dataclass
class Description(EnrichmentRequest):
    _KEY = "description"

    length: int = 1

    def __init__(self, length: int):
        super().__init__(Description._KEY)
        self.length = length

    @staticmethod
    def from_dict(dictionary: dict) -> "Description":
        return Description(**dictionary)

    def to_dict(self) -> dict:
        return {"length": self.length}


@dataclass
class Enrichment:
    description: Description = None

    _map: dict = None

    def __init__(self, description: dict = None):
        self.description = Description.from_dict(description)
        print(description)
        self._map = {self.description.key: self.description}

    def map(self):
        return self._map

    def to_dict(self) -> dict:
        result = {}

        if self.description:
            result[self.description.key] = self.description.to_dict()

        return result


@dataclass
class EnrichmentResult:
    attribute: str
    value: str
    error: str
    status: str

    def to_dict(self) -> dict:
        return {"attribute": self.attribute, "value": self.value, "error": self.error, "status": self.status}
