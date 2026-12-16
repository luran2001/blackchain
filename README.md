# blackchain
All runs use one Apple M1 host with 16GB of memory and macOS15.4, Python3.9.13, Web3.py7.14.0, and Foundry1.5.0. Anvil listens on 127.0.0.1:8545, mines each transaction on arrival, and uses a base fee of 0 and a block gas limit of 100000000. The chain has no public mempool. Every worker transaction uses a gas price of 20. Account~0 deploys the contracts and workeri uses accounti. A setting with at most 15 workers uses 20 accounts; a setting with 50 workers uses 80 accounts. That account count does not change across the three mechanisms.

The compiler settings are Solidity0.8.30, an optimizer with 50 runs and EVM version prague. Each round publishes a new pool from the same image directory and the same payload.json. Inputs are grayscale 20 * 20 images. Pools of 5, 15, and 30 tasks use the first files in sorted order; a pool of 100 tasks cycles through the 99 files. Every task has resource requirement 200 and a deadline of the publication block plus 100000 blocks. The model is the same INT8 multilayer perceptron, with layer sizes 400, 32, 16, and 10. Workers are separate Python processes, start together, and stop after at most three completions.


We plan to open-source the project gradually; however, due to current data confidentiality constraints, it cannot be made public immediately following the publication of the paper.
