package com.jupiter.common.wallet;

import cn.hutool.core.codec.Base64;
import com.jupiter.common.config.JupiterConfig;
import lombok.Getter;
import org.sol4k.*;

import java.math.BigInteger;

/**
 * Solana钱包工具类 - 使用 sol4k SDK 0.5.16
 */

@Getter
public class SolanaWallet {

    private final Connection connection;
    private final JupiterConfig config;

    public SolanaWallet(JupiterConfig config) {
        // 初始化连接
        this.connection = new Connection(config.getRpcUrl());
        // 保存配置
        this.config = config;
    }

    /**
     * 通过钱包私钥获取钱包公钥
     * @return 钱包公钥
     */
    public PublicKey getPublicKey() {
        // 将Base58编码的私钥字符串解码为字节数组
        byte[] secretKeyBytes = Base58.decode(config.getPrivateKey());
        return Keypair.fromSecretKey(secretKeyBytes).getPublicKey();
    }

    /**
     * 根据私钥字符串获取钱包公钥
     * @param privateKey Base58编码的私钥字符串
     * @return 钱包公钥
     */
    public PublicKey getPublicKey(String privateKey) {
        // 将Base58编码的私钥字符串解码为字节数组
        byte[] secretKeyBytes = Base58.decode(privateKey);
        return Keypair.fromSecretKey(secretKeyBytes).getPublicKey();
    }

    /**
     * 根据获取钱包地址
     * @return 钱包地址
     */
    public String getAddress() {
        return getPublicKey().toBase58();
    }

    /**
     * 根据私钥获取钱包地址
     * @param privateKey Base58编码的私钥字符串
     * @return 钱包地址
     */
    public String getAddress(String privateKey) {
        return getPublicKey(privateKey).toBase58();
    }

    /**
     * 根据私钥获取钱包余额
     * @return 钱包余额
     */
    public BigInteger getBalance() {
        return connection.getBalance(getPublicKey());
    }

    /**
     * 获取指定钱包地址的余额
     * @param walletAddress 钱包地址
     * @return 钱包余额
     * @throws IllegalArgumentException 如果钱包地址无效
     */
    public BigInteger getBalance(String walletAddress) {
        return connection.getBalance(new PublicKey(walletAddress));
    }

    /**
     * 生成一个随机的新钱包
     * 并打印钱包的私钥、公钥和地址
     * 注意：生成的钱包私钥是随机的，每次调用都会生成一个新的
     */
    public Keypair generateNewWallet() {
        Keypair keypair = Keypair.generate();
        // 获得钱包私钥
        String walletPrivateKey = Base58.encode(keypair.getSecret());
        // 获取钱包公钥
        String walletPublicKey = keypair.getPublicKey().toString();
        return keypair;
    }

    /**
     * 请求Solana网络中指定钱包地址的Solana测试代币
     * 备注：返回code是429错误代表水龙头网络繁忙，请稍后再试，否则领取成功
     * @param walletAddress 钱包地址
     * @return 请求结果
     */
    public String requestAirdrop(String walletAddress){
        // 注意：此调用可能会受到RPC节点的速率限制，并且会不时失败
        return connection.requestAirdrop(new PublicKey(walletAddress), 1_000_000_000);
    }

    /**
     * 获取指定钱包地址的账户信息
     * @param walletAddress 钱包地址
     * @return 账户信息
     */
    public String getAccountInfo(String walletAddress){
        //return connection.getAccountInfo(new PublicKey(walletAddress)).getLamports().toString();
        return connection.getAccountInfo(new PublicKey(walletAddress)).toString();
    }

    /**
     * 签署交易方法
     * 根据传入的交易数据进行签名，并返回Base64编码的签名交易
     * 使用Transaction.from()方法从Base64编码的交易数据创建Transaction对象
     * 从配置中获取Base58编码的私钥，并解码为字节数组
     * 使用Keypair.fromSecretKey()方法从私钥字节数组创建Keypair对象
     * 调用transaction.sign()方法使用密钥对交易进行签名
     * 使用transaction.serialize()方法序列化已签名的交易
     * 将序列化的字节数组通过Base64编码为字符串并返回
     * 这样就完成了对Jupiter API返回的交易数据进行签名，并返回签名后的Base64编码交易字符串，可以用于后续提交到区块链。
     * 注意：transactionData必须是Base64编码的字符串，且符合Transaction.from()
     * @param transactionData Base64编码的交易数据
     * @return 签名后的交易Base64字符串
     */
    public String signedTransactionBase64(String transactionData) {
        try {
            // 从Base64编码的交易数据创建Transaction对象
            Transaction transaction = Transaction.from(transactionData);

            // 获取私钥并创建Keypair
            byte[] secretKeyBytes = Base58.decode(config.getPrivateKey());
            Keypair keypair = Keypair.fromSecretKey(secretKeyBytes);

            // 签名交易
            transaction.sign(keypair);

            // 序列化交易并转换为Base64字符串
            byte[] serializedTransaction = transaction.serialize();
            return Base64.encode(serializedTransaction);
        } catch (Exception e) {
            throw new RuntimeException("签名交易失败: " + e.getMessage(), e);
        }
    }

}