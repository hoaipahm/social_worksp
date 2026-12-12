# ADR-023: Clarify Encrypted Telegram Transport

| Field | Value |
| :--- | :--- |
| Status | Accepted by the user on 12 December 2026 before authenticated S4 |
| Decision | Official TDLib/MTProto for Telegram; TLS remains mandatory for HTTP/Web/Email |

## Context

The original K6 wording required TLS for every connection while S4 required official TDLib. TDLib may carry encrypted MTProto payloads over TCP; this is not equivalent to TLS. Android usesCleartextTraffic=false does not certify native traffic as TLS. The pinned source includes td/mtproto/TcpTransport.cpp.

## Decision

Require encrypted connections. HTTP/Web/Email must validate TLS certificates/hostnames; no cleartext HTTP/IMAP/SMTP. Telegram uses official TDLib's MTProto and is described accurately. Do not call its default TCP transport TLS or claim end-to-end encryption for cloud chats. Do not add a proxy/backend or substitute an unofficial library to disguise the distinction.

## Consequences

K6 in the system specification and diagrams reflects the actual accepted protocol. This is a requirements clarification, not proof that S4 passed or that every TDLib network path was audited. If universal transport TLS were required later, supported enforcement would need a separate investigation before authentication.

## Retained references

- [MTProto transports](https://core.telegram.org/mtproto/transports)
- [MTProto protocol](https://core.telegram.org/mtproto)
