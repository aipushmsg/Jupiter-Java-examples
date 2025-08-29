package com.jupiter.common.wallet;

import com.jupiter.common.config.JupiterConfig;
import org.sol4k.Base58;
import org.sol4k.Keypair;

public class Test {
    public static void main(String[] args) throws Exception {
        // 初始化配置
        JupiterConfig config = new JupiterConfig();
        SolanaWallet wallet = new SolanaWallet(config);

        // 使用已有钱包
        System.out.println("获取指定钱包余额: " + wallet.getBalance("DbcQevyYnRKM5vxLZDsJBzD7MjRb2xKXGdVCHNBiHu5G"));
        System.out.println("钱包余额: " + wallet.getBalance());

        // 获取新钱包
//        Keypair keypair = wallet.generateNewWallet();
//        System.out.println("钱包私钥: " + Base58.encode(keypair.getSecret()));
//        System.out.println("钱包公钥: " + keypair.getPublicKey());
//        System.out.println("钱包地址: " + keypair.getPublicKey().toBase58());

        //System.out.println("领取空投: " + wallet.requestAirdrop("DbcQevyYnRKM5vxLZDsJBzD7MjRb2xKXGdVCHNBiHu5G"));

        // 获取钱包信息
        System.out.println(wallet.getAccountInfo("DbcQevyYnRKM5vxLZDsJBzD7MjRb2xKXGdVCHNBiHu5G"));
    }

}
