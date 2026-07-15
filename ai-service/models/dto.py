from dataclasses import dataclass, field


@dataclass
class ChatRequestDTO:
    message: str = ""
    history: list = field(default_factory=list)
    action: str = ""
    chat_status: str = ""
    is_admin: bool = False
    admin_context: str = ""
    admin_data: dict = field(default_factory=dict)

    @classmethod
    def from_dict(cls, data):
        return cls(
            message=(data.get("message") or "").strip(),
            history=data.get("history") or [],
            action=(data.get("action") or data.get("selectedOption") or "").strip(),
            chat_status=(data.get("chatStatus") or "").strip(),
            is_admin=data.get("isAdmin") == True,
            admin_context=(data.get("adminContext") or "").strip(),
            admin_data=data.get("adminData") if isinstance(data.get("adminData"), dict) else {},
        )
