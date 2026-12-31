| Item | Setting |
| --- | --- |
| Test network | Local Anvil |
| Anvil version | 1.5.0 |
| Block interval | 5 seconds |
| Solidity | 0.8.30, as stated in the paper |
| Hardware | MacBook Air, Apple M1, 8 cores, 16 GB |
| System | macOS 15.4 |
| Default RPC | `http://127.0.0.1:8547` |

Set the block interval explicitly when starting Anvil, for example:

bash
anvil --block-time 5 --port 8547
