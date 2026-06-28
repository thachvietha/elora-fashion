from dataclasses import dataclass, field


@dataclass
class ChatRequestDTO:
    message: str = ""
    history: list = field(default_factory=list)

    @classmethod
    def from_dict(cls, data):
        return cls(
            message=(data.get("message") or "").strip(),
            history=data.get("history") or [],
        )
