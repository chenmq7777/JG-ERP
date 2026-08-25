-- MySQL dump 10.13  Distrib 8.0.46, for Win64 (x86_64)
--
-- Host: localhost    Database: textile_erp
-- ------------------------------------------------------
-- Server version	8.0.46

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Current Database: `textile_erp`
--

CREATE DATABASE /*!32312 IF NOT EXISTS*/ `textile_erp` /*!40100 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci */ /*!80016 DEFAULT ENCRYPTION='N' */;

USE `textile_erp`;

--
-- Table structure for table `acceptance_records`
--

DROP TABLE IF EXISTS `acceptance_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `acceptance_records` (
  `acceptance_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `related_invoice_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `acceptance_date` date NOT NULL,
  `due_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`acceptance_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `acceptance_records`
--

LOCK TABLES `acceptance_records` WRITE;
/*!40000 ALTER TABLE `acceptance_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `acceptance_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ap_vouchers`
--

DROP TABLE IF EXISTS `ap_vouchers`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ap_vouchers` (
  `voucher_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `category` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `accounting_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`voucher_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ap_vouchers`
--

LOCK TABLES `ap_vouchers` WRITE;
/*!40000 ALTER TABLE `ap_vouchers` DISABLE KEYS */;
/*!40000 ALTER TABLE `ap_vouchers` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `ar_invoices`
--

DROP TABLE IF EXISTS `ar_invoices`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `ar_invoices` (
  `invoice_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sales_order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `invoice_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  PRIMARY KEY (`invoice_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `ar_invoices`
--

LOCK TABLES `ar_invoices` WRITE;
/*!40000 ALTER TABLE `ar_invoices` DISABLE KEYS */;
/*!40000 ALTER TABLE `ar_invoices` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auth_roles`
--

DROP TABLE IF EXISTS `auth_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auth_roles` (
  `role_code` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `role_name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'ACTIVE',
  `description` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '',
  `is_system` tinyint(1) NOT NULL DEFAULT '0',
  `is_super_admin_role` tinyint(1) NOT NULL DEFAULT '0',
  `created_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `updated_at` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auth_roles`
--

LOCK TABLES `auth_roles` WRITE;
/*!40000 ALTER TABLE `auth_roles` DISABLE KEYS */;
INSERT INTO `auth_roles` VALUES ('ADMIN','系统管理员','ACTIVE','系统内置超级管理员角色',1,1,'2026-06-02 05:06:34','2026-06-02 05:06:34'),('BOSS','老板','ACTIVE','系统内置老板任务下达角色',1,0,'2026-06-16 11:05:47','2026-06-16 11:05:47'),('CLERK','理单员','ACTIVE','系统内置理单员角色',1,0,'2026-06-16 11:05:47','2026-06-16 11:05:47'),('FINANCE','财务','ACTIVE','系统内置财务角色',1,0,'2026-06-02 05:06:34','2026-06-02 05:06:34'),('MERCHANDISER','跟单','ACTIVE','系统内置跟单角色',1,0,'2026-06-02 05:06:34','2026-06-02 05:06:34'),('SALES','销售','ACTIVE','系统内置销售角色',1,0,'2026-06-02 05:06:34','2026-06-02 05:06:34'),('WAREHOUSE','仓库','ACTIVE','系统内置仓库角色',1,0,'2026-06-02 05:06:34','2026-06-02 05:06:34');
/*!40000 ALTER TABLE `auth_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `auth_sessions`
--

DROP TABLE IF EXISTS `auth_sessions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `auth_sessions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `access_token_hash` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `refresh_token_hash` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `access_expires_at` timestamp NOT NULL,
  `refresh_expires_at` timestamp NOT NULL,
  `created_at` timestamp NOT NULL,
  `revoked_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_auth_sessions_access_hash` (`access_token_hash`),
  UNIQUE KEY `uk_auth_sessions_refresh_hash` (`refresh_token_hash`),
  KEY `fk_auth_sessions_user` (`user_id`),
  CONSTRAINT `fk_auth_sessions_user` FOREIGN KEY (`user_id`) REFERENCES `user_accounts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=55 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `auth_sessions`
--

LOCK TABLES `auth_sessions` WRITE;
/*!40000 ALTER TABLE `auth_sessions` DISABLE KEYS */;
INSERT INTO `auth_sessions` VALUES (1,1,'e7e302fd2b371758acefca7783f8c96c184439136591d1a1f28ce2d04fc2fbd6','4f9269c7293a42a4c3eda21d6b8e6b84901afe892c7bd088a5348cfe6f6c5fbb','2026-06-01 17:02:27','2026-06-08 16:32:27','2026-06-01 16:32:27',NULL),(2,1,'e333442d6b691b7487f5f44bae87d7f4eef63b4ac5ba7ab836ad21b1a803b46e','ba987d33a9d2a5e53da00f7520efaf79124e8ea0385b595226e132eb45e48b27','2026-06-01 17:02:29','2026-06-08 16:32:29','2026-06-01 16:32:29',NULL),(3,1,'77a4569ed63868dd3f388a40b8a53b14b8bd5636edaf6cc30d7cbf9b0dc6615c','efedb94f05c5ce54d79f35df1e42b4e7f70ff0e0b9051fbecf58389833229f10','2026-06-01 17:02:52','2026-06-08 16:32:52','2026-06-01 16:32:52',NULL),(4,1,'bfaa92f43e7697a3132fb7e466471586688fa3074c43be2df5f6c619cff53c7b','96f736610d8ebe0edcae4ce83f85cd110db8cd76b4a45515b7b11f6ec4d8eae2','2026-06-01 17:03:35','2026-06-08 16:33:35','2026-06-01 16:33:35','2026-06-01 16:35:40'),(5,1,'920fe23ed7f95c1af2a9c23a5414b6fe499847feca8ee06c84fc3738bc2d3959','c24b9f5fec22244015180ffb855d48640162721be492e5fa0f679d03c4bc1e0d','2026-06-01 17:05:50','2026-06-08 16:35:50','2026-06-01 16:35:50',NULL),(6,1,'e9286c8d5df3ee668ab02f55f5034de6f65794b2a9b7a596e75e73fdcf1c378f','6e38f64a3f3f5216b36a02d654fe1dde0ef4c4a92094faaeb83c6028b1ad63c1','2026-06-02 06:03:51','2026-06-09 05:33:51','2026-06-02 05:33:51',NULL),(7,1,'8bc31282cb360e6bbe9ac2a90fe4d58c3646838e9576e2778231db1865f445c7','19d19617ba62a7c61259ba775b22be9ba64e7b061526729f1281f0cfdf44b9e6','2026-06-02 10:46:41','2026-06-09 10:16:41','2026-06-02 10:16:41',NULL),(8,1,'f0b83256964ed46fbef4d0a504b72f190fbbbb1bd49a183630cd6aeab9eb3b44','ebc016ed8e6f58573b0c51901ba5bbf684b6d54c72f41c32eb3e26c6b857243f','2026-06-02 11:23:06','2026-06-09 10:53:06','2026-06-02 10:52:55','2026-06-02 10:53:10'),(9,1,'5d5b9db64f937b625a939ac9a84c0a3609a6695f9036181f9e1947ddad54956f','828db27a30f7f8bac0d67d8e2f51b4c61383ead84949a549553797862dbd551d','2026-06-02 11:23:52','2026-06-09 10:53:52','2026-06-02 10:53:13','2026-06-02 10:53:54'),(10,1,'9389c02e02b969f2249144a7b455155ac4a4b1b43c84a750f489d350aabf252f','da02e48d80a40b7617ae65ea297b7e53398ef3602fd03a2559190bc796e62e24','2026-06-02 11:24:15','2026-06-09 10:54:15','2026-06-02 10:54:00','2026-06-02 10:59:01'),(11,1,'1060e23a5eb47d807f757cec2c570865bf9d0511808c89266f63d0dd1a73c13e','f8d95f9aa11b11d2c0fd612ca39ea98b8919ba68d72b0dbbdbfc40a3250fbd33','2026-06-02 11:29:14','2026-06-09 10:59:14','2026-06-02 10:59:07','2026-06-02 11:22:33'),(12,1,'84bce7e33cb8be66f1178fe39a3c23752336fb1235aaf69b4e7741c483ce7e1e','dff037013e4ddd75693d0d2687186c8f850f697c0f21d6ce3a032bd4f8eb3fa3','2026-06-02 11:32:21','2026-06-09 11:02:21','2026-06-02 11:02:21',NULL),(13,1,'06a8e4673697f9da74f610561d21f666cc5bcec5e48ed1581bc859ab84ad150d','89debe3a6358f94aaee8e437a07f41aa04327ed75e3da4b2d0409397d2bea82f','2026-06-02 11:33:22','2026-06-09 11:03:22','2026-06-02 11:03:22',NULL),(14,1,'b3311dc22ea72692292e0769fa1baf3178ce7fdd6cd534d2f94c6080be864550','5703d3fe5e5b3387f33c0c2eb93b4665bae7489c9225889c6a30e2ebf9456b3b','2026-06-02 11:33:58','2026-06-09 11:03:58','2026-06-02 11:03:58',NULL),(16,1,'86179deb481aaf3bd749568f017f7d4dfa216b744db7b542f402c5251b1a9cc0','d4fb71e257bc04dfb7c3fd21ff61324ea9a2f5c9d04c53f4ba8cef522570f9be','2026-06-02 11:33:58','2026-06-09 11:03:58','2026-06-02 11:03:58',NULL),(17,1,'7b96e58df072dc3b68aba5be32179390921a8bb8fc0aefc9f03072d9b0e787ec','1e117f8c7b3c41d5430e24239cec2dbec1eecab62eb561911c9a255dcbff5344','2026-06-02 11:34:21','2026-06-09 11:04:21','2026-06-02 11:04:21',NULL),(18,1,'102c5dfe0c3aab9987937237e0d48e4a7fbf2437f039e247e106d34f72e77b7d','8af10c353229061406036ccd6138a663e50a35b4a587ae2eacf5946536c9a4d7','2026-06-02 11:34:21','2026-06-09 11:04:21','2026-06-02 11:04:21',NULL),(19,1,'81467e9f0a2b3f2f5bed480da1258a24ca503d8b42f7c02daa17e96bac1f18b0','81d6719a9dd28e055fa056cbf965820aff50e0eff2ce0fa84bd9db2cdd4cb36f','2026-06-02 11:37:23','2026-06-09 11:07:23','2026-06-02 11:07:23',NULL),(20,1,'b51c63449c07dfa755d9be8b4ebb7a5668767b07673e6e9b3082802ce43de122','e12eed1cffa18b7f5560093a7ab0ac7b15fddad9a69b2f152758fb098e03fc91','2026-06-02 11:37:23','2026-06-09 11:07:23','2026-06-02 11:07:23',NULL),(21,1,'e6782506c91ff381a325091b8b520c56295d5e5d0bfdb8aabe2a47c1dd266ebf','3400c2b3e969944c0073d5dcfa2facf520cb3783aa299479a178ea3d1c1b8d17','2026-06-02 11:37:24','2026-06-09 11:07:24','2026-06-02 11:07:24',NULL),(22,1,'08702d838182f897503bc8ae7d0a7f5694cbeaed54bd65adf1846e60a62201f7','5669997895aeb8d1938e736e2862bb612ea670e4a4edd6e287344db5e50fa641','2026-06-02 11:37:44','2026-06-09 11:07:44','2026-06-02 11:07:44',NULL),(23,1,'483bb517ec6b5f30873b58263e69703bfe61f589091cd3c33a594c0802fb5234','52252ef42c435f57794716605446541b517331c21c02a0cc8b04162dba88ae71','2026-06-02 11:37:44','2026-06-09 11:07:44','2026-06-02 11:07:44',NULL),(24,1,'d9d0a4a96f3822b2492a303d0c5f85f2a8ba0aeaa5369821e6eca06fedf51383','d08d23e0061ec6f78aaaca31bb4a5d2b8175c6d2089721bb85ae4a9559d90c76','2026-06-02 11:39:36','2026-06-09 11:09:36','2026-06-02 11:09:36',NULL),(25,1,'ddd2cefabc1ca0e63a502bf713f18bc080bd51cbc55b63fb87031e232cd64f6d','3d3d0e0d90f39cffc4e0eb194ecb0a28e409d2e8764312f0311d96873883159c','2026-06-02 11:39:36','2026-06-09 11:09:36','2026-06-02 11:09:36',NULL),(26,1,'460c9d91bb8016ccd937e012b6f19f07fd7133bcc8dc3f36342947b915a8f344','64f51517a9a36664491045058e59ffaf29318d937f65f45e1ae5177bc00bd24d','2026-06-02 11:39:37','2026-06-09 11:09:37','2026-06-02 11:09:37',NULL),(27,1,'5466ae5b56258c1b1d954379fbdbe3578ce7fb81a2b841f605387e476badd68e','d19f087124b55be1ba9ac0ddc428881a454b291806d4c16f2828b11675aa52cf','2026-06-02 11:51:35','2026-06-09 11:21:35','2026-06-02 11:21:35',NULL),(28,1,'fa0a92d42028c03545a035547c79ab777cb0b79df23406c0d478cfa9f9697546','dc53f1be6fb3bf2b4a6f25735ab68c9ace68bb4923502c1abfc0c1e43087a7e0','2026-06-02 12:03:53','2026-06-09 11:33:53','2026-06-02 11:33:53','2026-06-02 11:34:11'),(29,1,'c0c9fc075203d315ca628a2c52b9e640b3bd03bf5181cbb106e9e25356e54be5','99aa3f94de67b905b88bce79384dd7c2e58e0d140cefaf1054bc3fbf779d2fda','2026-06-02 12:09:25','2026-06-09 11:39:25','2026-06-02 11:34:55',NULL),(30,3,'2dcb6aeab3d53f82190a80dd51466e153abd6af57be6867507893a0ed8dd5a04','33630f1e3838ff6b6ec5a2a6f5b8610bb191f03e93de6ec9c0f111b0f2deca0f','2026-06-02 12:06:05','2026-06-09 11:36:05','2026-06-02 11:36:05','2026-06-02 11:37:25'),(31,3,'0b9812ac86c15dc5cf6f39ed762e5b4695902bb28d4c50b7cf8acd84d919384b','a4ecc6926eb0102fac3358f062244b4a6190cebca4ce3b487d8c5eff6c81de73','2026-06-02 12:20:48','2026-06-09 11:50:48','2026-06-02 11:50:48','2026-06-02 11:51:19'),(32,2,'14d7c601002a2967c4a8207ea025bc3d8f3b478614e5291dd4f043fe93512bbd','513b70d1dd7663a59c2cf9f659b87a321b772bfcea956a2c61f46a90835a2024','2026-06-02 12:22:16','2026-06-09 11:52:16','2026-06-02 11:52:16','2026-06-02 11:53:11'),(33,2,'a96803dacbf55d0affaeb9d6a01e511f08d02337fe5f4784073eef540c5311e9','e471ca31e8bf4f39925d72b373c0e18c120685bb4d3623a2d0a0ed2ecf2975dd','2026-06-02 12:23:13','2026-06-09 11:53:13','2026-06-02 11:53:13','2026-06-16 11:08:01'),(34,2,'15206f196e13294ef1e47dd6f25e60d980fc56e618b78965bde2428252950c3f','ef9c2a415d5daa13a791f43c1ba5d50a13730c27a948ecd2150ef257a3dbbde3','2026-06-16 11:36:40','2026-06-23 11:06:40','2026-06-16 11:06:40','2026-06-16 11:06:44'),(35,1,'c569d30c4fbe7ea21f9b26237e3085923d3855c546fa1db5d800a9d61c72394a','62e758a5f17cfb85f79fe0960c054a2c8569143fea7c28b21402e7ce53d27b6b','2026-06-16 11:36:46','2026-06-23 11:06:46','2026-06-16 11:06:46',NULL),(36,1,'f8e91daa948555b9ae242a8e87f1fdbeec5dec07c3f1ed0028132fb66ee404e9','2a63933fe33dc9562b8eccbfadf51b57dda13bfbb6c0885735cc08a1e7059497','2026-06-16 11:51:15','2026-06-23 11:21:15','2026-06-16 11:21:15',NULL),(37,1,'4061906a8dc33e74c8bde0822243ac1c6b83cf54607b616baa5ade2aa8626ce0','8f5fbb34a598926ca7832d7543dc9c99e5545c0314aba58a6beb6194aa2c273a','2026-06-16 11:54:46','2026-06-23 11:24:46','2026-06-16 11:24:46',NULL),(38,1,'b2495e702d7fa46ec76eb08619a8c22a1b41896970d660242d3556af4516c5c9','9a9e705d15e0df895719257d15317d99e743756a65450e4e79b5443b81cb7176','2026-06-20 15:46:43','2026-06-27 15:16:43','2026-06-20 15:16:43','2026-06-20 15:30:37'),(39,1,'586faa0d921fa76e0633874a742582cf4bd9941d3e6611a2eb874ce17bb28c24','18bf09b67fe1e85561cf70ebd964a3cc022eedbd91ee26999c5be03ea78a4b91','2026-06-20 15:56:03','2026-06-27 15:26:03','2026-06-20 15:26:03',NULL),(40,1,'11d56d1f774d1908588a311a9a241977537fd4f6af89c8a642269eb69af10ba2','fcbd7ae9d7f5bf2a3126acbae09e90e9436d3ab1a02d8f98b561697579bbf8cd','2026-06-20 15:57:30','2026-06-27 15:27:30','2026-06-20 15:27:30',NULL),(41,8,'ef704000e960c6a3980c4ce2b362e6cc81b351c364e189482b622622b111d787','a29703c8ec2d59c6217c59aaeec6b2fcedc03913438af70a8e8b4af8ce7015fa','2026-06-20 15:57:48','2026-06-27 15:27:48','2026-06-20 15:27:48',NULL),(42,8,'50fde5c636536844d9c83a7ed9f8274d8696c1ac2f66523542f10e5c261a8749','cfe94380e73ad3ac8ec068b0e11353dba5d3de4fe4e2400618688690d21b4c82','2026-06-20 16:00:48','2026-06-27 15:30:48','2026-06-20 15:30:48',NULL),(43,8,'5c0a9fcef692d6be234ac0ec5c6d595508476846d3215e0e262ac4a7c470b4e8','93065810c1e4cf9df8b7ea2a43f8ca5c16d1fcca162cb414d92732a6bc53f9a2','2026-06-20 16:32:00','2026-06-27 16:02:00','2026-06-20 16:02:00',NULL),(44,8,'8286977676ec610000dbaf900d804c5f384c66fc2200b2493a54fbe3a57719c2','c1b4883b8a96d25ffcb8a6579f7115ea42feb73119a450a8b0a1367f914c24e4','2026-06-20 17:04:52','2026-06-27 16:34:52','2026-06-20 16:34:52','2026-06-20 17:01:41'),(45,1,'3bf202a286a2d6468d4dc145e99e797428ecf8337bc7bd6ec158dba02be39b61','0a7d2e588dfa8e01c6db65cd512b3b595beaada394dfd23feea8e6b40fe166b0','2026-06-20 17:33:28','2026-06-27 17:03:28','2026-06-20 17:01:47','2026-06-20 17:03:29'),(46,1,'6fc0643669088908e5832ca84a677a3df8a8e91d576e1d07215c3c57d007e72c','43bec5a05e39b917ebd9ce083993f5d283338113b43c8b730e4c713df5db6725','2026-06-20 17:35:21','2026-06-27 17:05:21','2026-06-20 17:03:35','2026-06-20 17:05:23'),(47,1,'e0e394576d01d3af95196c6ef203ea887727b87f2414a6aa4a5f58c1965a2a72','2b20d6a048807e5bbef73a723d359ad5d5d2579f4e8c9e0231be1fcfaff93dd9','2026-06-20 17:35:44','2026-06-27 17:05:44','2026-06-20 17:05:37',NULL),(48,1,'1c44d46ee959e79e0c7fec5a35a4c1954691286e3a56fd6b232d4de44e75a874','233f6d28196b91b766c7b83c2abc7173745ab163acd3d9e7fd1e69e84bc408a1','2026-06-20 18:18:00','2026-06-27 17:48:00','2026-06-20 17:48:00',NULL),(49,1,'3423aecbddd6a7c145880876f440a40aa39401c08431faa75d3f25e5f51a2302','a4ab508d6b8de5bed8fe119c18f3722911e38229d3c4ebd64c7ba2086b8bb245','2026-06-20 18:49:24','2026-06-27 18:19:24','2026-06-20 18:19:24',NULL),(50,1,'80c8f0b7fee782027fc0e3542da7a76675537630aec90160a280814d22cf6e1c','5c7a4a543bd10897e0bb908ea055fed19a1cb5b8ebeebf1e7ad1645d3f5d3772','2026-06-21 01:57:39','2026-06-28 01:27:39','2026-06-21 01:27:39',NULL),(51,1,'e5e59ed7eefad1e1e13158a1ed36265a0ffc4906df67cbf627f0c981f53786de','d9a1fe492a8f514aa86bb86a91d789b9d7b0da53c1818a86505db41e5cdbfa9b','2026-06-21 03:25:49','2026-06-28 02:55:49','2026-06-21 02:55:49',NULL),(52,1,'95f657619f6e1d626fd487a2a17eabfc654e3bb6dac75f7db356f7a4c8b52869','46e2540b399f1ae31192d3dca48e6b4fee9321a119f8669855f3474223169abc','2026-06-21 04:03:01','2026-06-28 03:33:01','2026-06-21 03:33:01',NULL),(53,1,'691dd42a259f94870188f0ef03fe28b008d19ad18e9563e1f1a0873f40a5efac','39df48b72f0de3625d4b6465f14d19f0e3f31da8fd7a7f6f8235e4f0abd8c26d','2026-06-21 06:33:12','2026-06-28 06:03:12','2026-06-21 06:03:12',NULL),(54,1,'a70a8de5ddac1da7eedd661c40ebd3c10a84ccf3507bd71ce85b5aea22c636e3','6a4e967e2cb3046ec476aa9f21263f843aef1c402086cbcdcf5dbdd91e99f022','2026-06-22 05:31:19','2026-06-29 05:01:19','2026-06-22 05:01:19',NULL);
/*!40000 ALTER TABLE `auth_sessions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `batch_delivery_request_records`
--

DROP TABLE IF EXISTS `batch_delivery_request_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `batch_delivery_request_records` (
  `request_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payload_fingerprint` varchar(512) COLLATE utf8mb4_unicode_ci NOT NULL,
  `delivery_nos_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`request_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `batch_delivery_request_records`
--

LOCK TABLES `batch_delivery_request_records` WRITE;
/*!40000 ALTER TABLE `batch_delivery_request_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `batch_delivery_request_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `batch_inbounds`
--

DROP TABLE IF EXISTS `batch_inbounds`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `batch_inbounds` (
  `inbound_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `warehouse_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `batch_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `inbound_date` date NOT NULL,
  `received_qty` decimal(18,2) NOT NULL,
  `passed_qty` decimal(18,2) NOT NULL,
  `failed_qty` decimal(18,2) NOT NULL,
  `unit_cost` decimal(18,2) NOT NULL,
  `quality_inspection_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`inbound_no`),
  KEY `idx_batch_inbounds_quality_inspection_no` (`quality_inspection_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `batch_inbounds`
--

LOCK TABLES `batch_inbounds` WRITE;
/*!40000 ALTER TABLE `batch_inbounds` DISABLE KEYS */;
/*!40000 ALTER TABLE `batch_inbounds` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `batch_lots`
--

DROP TABLE IF EXISTS `batch_lots`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `batch_lots` (
  `batch_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `warehouse_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit_cost` decimal(18,2) NOT NULL,
  PRIMARY KEY (`batch_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `batch_lots`
--

LOCK TABLES `batch_lots` WRITE;
/*!40000 ALTER TABLE `batch_lots` DISABLE KEYS */;
/*!40000 ALTER TABLE `batch_lots` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `composite_processing_records`
--

DROP TABLE IF EXISTS `composite_processing_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `composite_processing_records` (
  `record_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `record_date` date NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `specification` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `composite_method` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity` decimal(18,2) NOT NULL,
  `unit` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `unit_price` decimal(18,3) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`record_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `composite_processing_records`
--

LOCK TABLES `composite_processing_records` WRITE;
/*!40000 ALTER TABLE `composite_processing_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `composite_processing_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `delivery_orders`
--

DROP TABLE IF EXISTS `delivery_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `delivery_orders` (
  `delivery_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sales_order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `delivery_date` date NOT NULL,
  `allocations_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `total_quantity` decimal(18,2) NOT NULL,
  `total_revenue` decimal(18,2) NOT NULL,
  `total_cost` decimal(18,2) NOT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_code` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`delivery_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `delivery_orders`
--

LOCK TABLES `delivery_orders` WRITE;
/*!40000 ALTER TABLE `delivery_orders` DISABLE KEYS */;
/*!40000 ALTER TABLE `delivery_orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `dyeing_processing_records`
--

DROP TABLE IF EXISTS `dyeing_processing_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `dyeing_processing_records` (
  `record_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `record_date` date NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `fabric_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `color_with_style_no` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `package_count` int NOT NULL,
  `weight_kg` decimal(18,2) NOT NULL,
  `unit_price` decimal(18,2) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`record_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `dyeing_processing_records`
--

LOCK TABLES `dyeing_processing_records` WRITE;
/*!40000 ALTER TABLE `dyeing_processing_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `dyeing_processing_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finance_pending_rework_candidates`
--

DROP TABLE IF EXISTS `finance_pending_rework_candidates`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finance_pending_rework_candidates` (
  `rework_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `report_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `process_type` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `finishing_sub_process` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `outsource_factory` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `batch_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `rework_qty` decimal(18,2) NOT NULL,
  `processing_fee` decimal(18,2) NOT NULL,
  `initiated_at` timestamp NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`rework_no`),
  KEY `idx_finance_pending_rework_candidates_initiated_at` (`initiated_at` DESC,`rework_no` DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finance_pending_rework_candidates`
--

LOCK TABLES `finance_pending_rework_candidates` WRITE;
/*!40000 ALTER TABLE `finance_pending_rework_candidates` DISABLE KEYS */;
/*!40000 ALTER TABLE `finance_pending_rework_candidates` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `finishing_processing_records`
--

DROP TABLE IF EXISTS `finishing_processing_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `finishing_processing_records` (
  `record_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `record_date` date NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `specification` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `color_composition` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity_pieces` int NOT NULL,
  `weight_kg` decimal(18,2) NOT NULL,
  `unit_price` decimal(18,4) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`record_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `finishing_processing_records`
--

LOCK TABLES `finishing_processing_records` WRITE;
/*!40000 ALTER TABLE `finishing_processing_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `finishing_processing_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `flyway_schema_history`
--

DROP TABLE IF EXISTS `flyway_schema_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `flyway_schema_history` (
  `installed_rank` int NOT NULL,
  `version` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `description` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL,
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
  `script` varchar(1000) COLLATE utf8mb4_unicode_ci NOT NULL,
  `checksum` int DEFAULT NULL,
  `installed_by` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL,
  `installed_on` timestamp NOT NULL DEFAULT CURRENT_TIMESTAMP,
  `execution_time` int NOT NULL,
  `success` tinyint(1) NOT NULL,
  PRIMARY KEY (`installed_rank`),
  KEY `flyway_schema_history_s_idx` (`success`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `flyway_schema_history`
--

LOCK TABLES `flyway_schema_history` WRITE;
/*!40000 ALTER TABLE `flyway_schema_history` DISABLE KEYS */;
INSERT INTO `flyway_schema_history` VALUES (1,'1','init workflow tables','SQL','V1__init_workflow_tables.sql',369170803,'root','2026-06-01 15:29:02',474,1),(2,'2','init auth tables','SQL','V2__init_auth_tables.sql',-1942002609,'root','2026-06-01 16:31:57',222,1),(3,'3','extend standard rbac','SQL','V3__extend_standard_rbac.sql',2141053883,'root','2026-06-02 05:06:34',602,1),(4,'4','add clerk delivery role','SQL','V4__add_clerk_delivery_role.sql',-1779131642,'root','2026-06-16 11:05:47',24,1),(5,'5','add finance documents','SQL','V5__add_finance_documents.sql',1479317391,'root','2026-06-16 11:05:47',124,1),(6,'6','add production assignments','SQL','V6__add_production_assignments.sql',-845830693,'root','2026-06-16 11:05:47',81,1),(7,'7','add sales order planning fields','SQL','V7__add_sales_order_planning_fields.sql',1797545803,'root','2026-06-16 11:05:47',374,1),(8,'8','add sales order business fields','SQL','V8__add_sales_order_business_fields.sql',455846773,'root','2026-06-16 11:05:47',136,1),(9,'9','add boss role','SQL','V9__add_boss_role.sql',425962258,'root','2026-06-16 11:05:47',2,1),(10,'10','add sales order remark and actual delivery date','SQL','V10__add_sales_order_remark_and_actual_delivery_date.sql',-758004627,'root','2026-06-16 11:05:48',142,1),(11,'11','add delivery order item code','SQL','V11__add_delivery_order_item_code.sql',-451738820,'root','2026-06-16 11:05:48',179,1),(12,'12','add sales order weight and amount','SQL','V12__add_sales_order_weight_and_amount.sql',-857263061,'root','2026-06-16 11:05:48',244,1),(13,'13','remove legacy sales order confirm permission','SQL','V13__remove_legacy_sales_order_confirm_permission.sql',-526906020,'root','2026-06-16 11:05:48',10,1),(14,'14','add quality inspections','SQL','V14__add_quality_inspections.sql',637603147,'root','2026-06-16 11:05:49',527,1),(15,'15','add loss reviews','SQL','V15__add_loss_reviews.sql',-238893811,'root','2026-06-16 11:05:49',455,1),(16,'16','add invoice receipt records','SQL','V16__add_invoice_receipt_records.sql',-718816135,'root','2026-06-16 11:05:49',36,1),(17,'17','add raw material purchase records','SQL','V17__add_raw_material_purchase_records.sql',1809380860,'root','2026-06-17 19:03:50',36,1),(18,'18','add greige fabric records','SQL','V18__add_greige_fabric_records.sql',220951682,'root','2026-06-17 19:03:50',33,1),(19,'19','add dyeing processing records','SQL','V19__add_dyeing_processing_records.sql',-171345244,'root','2026-06-17 19:03:50',35,1),(20,'20','add finishing processing records','SQL','V20__add_finishing_processing_records.sql',1764385819,'root','2026-06-17 19:03:50',31,1),(21,'21','add composite processing records','SQL','V21__add_composite_processing_records.sql',-479026832,'root','2026-06-17 19:03:50',36,1),(22,'22','widen finishing processing unit price scale','SQL','V22__widen_finishing_processing_unit_price_scale.sql',1465409022,'root','2026-06-20 15:12:17',433,1),(23,'23','add process reworks json to production tasks','SQL','V23__add_process_reworks_json_to_production_tasks.sql',561397634,'root','2026-06-20 15:12:18',870,1),(24,'24','add rework settlement records','SQL','V24__add_rework_settlement_records.sql',-84583869,'root','2026-06-20 15:12:18',39,1),(25,'25','add batch delivery request records','SQL','V25__add_batch_delivery_request_records.sql',582381027,'root','2026-06-20 15:12:18',36,1),(26,'26','add finance pending rework candidates','SQL','V26__add_finance_pending_rework_candidates.sql',525862057,'root','2026-06-21 01:27:21',72,1);
/*!40000 ALTER TABLE `flyway_schema_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `greige_fabric_records`
--

DROP TABLE IF EXISTS `greige_fabric_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `greige_fabric_records` (
  `record_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `record_date` date NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `specification` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `package_count` int NOT NULL,
  `weight_kg` decimal(18,2) NOT NULL,
  `unit_price` decimal(18,2) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`record_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `greige_fabric_records`
--

LOCK TABLES `greige_fabric_records` WRITE;
/*!40000 ALTER TABLE `greige_fabric_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `greige_fabric_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice_receipt_records`
--

DROP TABLE IF EXISTS `invoice_receipt_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice_receipt_records` (
  `receipt_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `related_voucher_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `receipt_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`receipt_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice_receipt_records`
--

LOCK TABLES `invoice_receipt_records` WRITE;
/*!40000 ALTER TABLE `invoice_receipt_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `invoice_receipt_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `invoice_records`
--

DROP TABLE IF EXISTS `invoice_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `invoice_records` (
  `invoice_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sales_order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `invoice_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`invoice_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `invoice_records`
--

LOCK TABLES `invoice_records` WRITE;
/*!40000 ALTER TABLE `invoice_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `invoice_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `journal_entries`
--

DROP TABLE IF EXISTS `journal_entries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `journal_entries` (
  `entry_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `accounting_date` date NOT NULL,
  `source_type` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `source_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `lines_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`entry_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `journal_entries`
--

LOCK TABLES `journal_entries` WRITE;
/*!40000 ALTER TABLE `journal_entries` DISABLE KEYS */;
/*!40000 ALTER TABLE `journal_entries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `loss_reviews`
--

DROP TABLE IF EXISTS `loss_reviews`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `loss_reviews` (
  `review_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sales_order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reviewed_by` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loss_rate` decimal(10,4) NOT NULL,
  `total_shortage_qty` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reviewed_at` datetime NOT NULL,
  PRIMARY KEY (`review_no`),
  KEY `idx_loss_reviews_sales_order_reviewed_at` (`sales_order_no`,`reviewed_at`),
  CONSTRAINT `fk_loss_reviews_sales_order` FOREIGN KEY (`sales_order_no`) REFERENCES `sales_orders` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `loss_reviews`
--

LOCK TABLES `loss_reviews` WRITE;
/*!40000 ALTER TABLE `loss_reviews` DISABLE KEYS */;
/*!40000 ALTER TABLE `loss_reviews` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `partner_share_rules`
--

DROP TABLE IF EXISTS `partner_share_rules`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `partner_share_rules` (
  `partner_name` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `ratio` decimal(10,4) NOT NULL,
  PRIMARY KEY (`partner_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `partner_share_rules`
--

LOCK TABLES `partner_share_rules` WRITE;
/*!40000 ALTER TABLE `partner_share_rules` DISABLE KEYS */;
/*!40000 ALTER TABLE `partner_share_rules` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `payment_records`
--

DROP TABLE IF EXISTS `payment_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `payment_records` (
  `payment_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `vendor_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `related_voucher_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `payment_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`payment_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `payment_records`
--

LOCK TABLES `payment_records` WRITE;
/*!40000 ALTER TABLE `payment_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `payment_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `permissions`
--

DROP TABLE IF EXISTS `permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `code` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_type` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `module` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `parent_code` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `route_path` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `component_key` varchar(128) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `icon` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `api_method` varchar(16) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `api_pattern` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `sort` int NOT NULL DEFAULT '0',
  `visible` tinyint(1) NOT NULL DEFAULT '1',
  `enabled` tinyint(1) NOT NULL DEFAULT '1',
  `is_system` tinyint(1) NOT NULL DEFAULT '0',
  `description` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NOT NULL,
  `updated_at` timestamp NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_permissions_code` (`code`),
  KEY `fk_permissions_parent` (`parent_code`),
  CONSTRAINT `fk_permissions_parent` FOREIGN KEY (`parent_code`) REFERENCES `permissions` (`code`)
) ENGINE=InnoDB AUTO_INCREMENT=50 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `permissions`
--

LOCK TABLES `permissions` WRITE;
/*!40000 ALTER TABLE `permissions` DISABLE KEYS */;
INSERT INTO `permissions` VALUES (1,'dashboard:menu','工作台菜单','MENU','dashboard',NULL,'/','DashboardPage','dashboard',NULL,NULL,10,1,1,1,'工作台菜单','ACTIVE','2026-06-02 05:06:36','2026-06-02 05:06:36'),(2,'dashboard:route','工作台路由','ROUTE','dashboard','dashboard:menu','/','DashboardPage',NULL,NULL,NULL,11,0,1,1,'工作台访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(3,'sales-order:menu','销售单菜单','MENU','sales-order',NULL,'/sales','SalesOrderPage','shopping-cart',NULL,NULL,20,1,1,1,'销售单菜单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(4,'sales-order:route','销售单路由','ROUTE','sales-order','sales-order:menu','/sales','SalesOrderPage',NULL,NULL,NULL,21,0,1,1,'销售单访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(5,'sales-order:create','创建销售单','BUTTON','sales-order','sales-order:route',NULL,NULL,NULL,'POST','/api/sales-orders',22,0,1,1,'创建销售单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(7,'production-task:menu','生产任务菜单','MENU','production-task',NULL,'/production','ProductionTaskPage','factory',NULL,NULL,30,1,1,1,'生产任务菜单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(8,'production-task:route','生产任务路由','ROUTE','production-task','production-task:menu','/production','ProductionTaskPage',NULL,NULL,NULL,31,0,1,1,'生产任务访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(9,'production-task:report-process','上报生产进度','BUTTON','production-task','production-task:route',NULL,NULL,NULL,'POST','/api/production-tasks/*/process-reports',32,0,1,1,'上报生产进度','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(10,'inventory:menu','库存菜单','MENU','inventory',NULL,'/inventory','InventoryPage','boxes',NULL,NULL,40,1,1,1,'库存菜单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(11,'inventory:route','库存路由','ROUTE','inventory','inventory:menu','/inventory','InventoryPage',NULL,NULL,NULL,41,0,1,1,'库存访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(12,'inventory:opening-batch:create','创建期初批次','BUTTON','inventory','inventory:route',NULL,NULL,NULL,'POST','/api/inventory/opening-batches',42,0,1,1,'创建期初批次','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(13,'inventory:inbound','库存入库','BUTTON','inventory','inventory:route',NULL,NULL,NULL,'POST','/api/production-tasks/*/inbounds',43,0,1,1,'库存入库','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(14,'delivery-order:create','创建发货单','BUTTON','inventory','inventory:route',NULL,NULL,NULL,'POST','/api/delivery-orders',44,0,1,1,'创建发货单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(15,'finance:menu','财务菜单','MENU','finance',NULL,'/finance','FinancePage','wallet',NULL,NULL,50,1,1,1,'财务菜单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(16,'finance:route','财务路由','ROUTE','finance','finance:menu','/finance','FinancePage',NULL,NULL,NULL,51,0,1,1,'财务访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(17,'finance:expense:approve','审批费用单','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/production-tasks/*/expenses',52,0,1,1,'审批费用单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(18,'finance:profit-share:view','查看分成利润','API','finance','finance:route',NULL,NULL,NULL,'GET','/api/reports/profit-share/*',53,0,1,1,'查看分成利润','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(19,'account:menu','账号菜单','MENU','account',NULL,'/accounts','AccountPage','users',NULL,NULL,60,1,1,1,'账号菜单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(20,'account:route','账号路由','ROUTE','account','account:menu','/accounts','AccountPage',NULL,NULL,NULL,61,0,1,1,'账号访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(21,'account:user:pending:list','查看待审批用户','API','account','account:route',NULL,NULL,NULL,'GET','/api/admin/users/pending',62,0,1,1,'查看待审批用户','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(22,'account:user:approve','审批用户','BUTTON','account','account:route',NULL,NULL,NULL,'POST','/api/admin/users/*/approve',63,0,1,1,'审批用户','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(23,'account:user:reject','驳回用户','BUTTON','account','account:route',NULL,NULL,NULL,'POST','/api/admin/users/*/reject',64,0,1,1,'驳回用户','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(24,'account:user:disable','停用用户','BUTTON','account','account:route',NULL,NULL,NULL,'POST','/api/admin/users/*/disable',65,0,1,1,'停用用户','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(25,'role:menu','角色菜单','MENU','role','account:menu','/roles','RolePage','shield',NULL,NULL,70,1,1,1,'角色菜单','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(26,'role:route','角色路由','ROUTE','role','role:menu','/roles','RolePage',NULL,NULL,NULL,71,0,1,1,'角色访问权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(27,'role:list','查看角色列表','API','role','role:route',NULL,NULL,NULL,'GET','/api/admin/roles',72,0,1,1,'查看角色列表','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(28,'role:create','创建角色','BUTTON','role','role:route',NULL,NULL,NULL,'POST','/api/admin/roles',73,0,1,1,'创建角色','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(29,'role:update','更新角色','BUTTON','role','role:route',NULL,NULL,NULL,'PUT','/api/admin/roles/*',74,0,1,1,'更新角色','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(30,'role:assign-permissions','分配角色权限','BUTTON','role','role:route',NULL,NULL,NULL,'PUT','/api/admin/roles/*/permissions',75,0,1,1,'分配角色权限','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(31,'permission:tree:view','查看权限树','API','role','role:route',NULL,NULL,NULL,'GET','/api/admin/permissions/tree',76,0,1,1,'查看权限树','ACTIVE','2026-06-02 05:06:37','2026-06-02 05:06:37'),(32,'account:user:list','查看已管理账号','API','account','account:route',NULL,NULL,NULL,'GET','/api/admin/users',66,0,1,1,'查看已管理账号','ACTIVE','2026-06-02 11:06:53','2026-06-02 11:06:53'),(33,'account:user:update','更新账号角色','BUTTON','account','account:route',NULL,NULL,NULL,'PUT','/api/admin/users/*/assignment',67,0,1,1,'更新账号角色','ACTIVE','2026-06-02 11:06:53','2026-06-02 11:06:53'),(34,'account:user:enable','启用用户','BUTTON','account','account:route',NULL,NULL,NULL,'POST','/api/admin/users/*/enable',68,0,1,1,'启用用户','ACTIVE','2026-06-02 11:06:53','2026-06-02 11:06:53'),(35,'role:delete','删除角色','BUTTON','role','role:route',NULL,NULL,NULL,'DELETE','/api/admin/roles/*',76,0,1,1,'删除角色','ACTIVE','2026-06-02 11:06:53','2026-06-02 11:06:53'),(36,'production-assignment:menu','任务下达菜单','MENU','production-assignment',NULL,'/task-issuance','TaskIssuancePage','clipboard',NULL,NULL,24,1,1,1,'老板任务下达菜单','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(37,'production-assignment:route','任务下达路由','ROUTE','production-assignment','production-assignment:menu','/task-issuance','TaskIssuancePage',NULL,NULL,NULL,25,0,1,1,'任务下达访问权限','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(38,'production-assignment:workbench:view','查看任务下达工作台','API','production-assignment','production-assignment:route',NULL,NULL,NULL,'GET','/api/production-assignment-workbench',26,0,1,1,'查看任务下达工作台','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(39,'production-assignment:create','下达生产任务','BUTTON','production-assignment','production-assignment:route',NULL,NULL,NULL,'POST','/api/sales-orders/*/production-assignments',27,0,1,1,'下达生产任务','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(40,'delivery:menu','发货菜单','MENU','delivery',NULL,'/delivery','DeliveryPage','van',NULL,NULL,45,1,1,1,'发货菜单','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(41,'delivery:route','发货路由','ROUTE','delivery','delivery:menu','/delivery','DeliveryPage',NULL,NULL,NULL,46,0,1,1,'发货访问权限','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(42,'delivery:workbench:view','查看发货工作台','API','delivery','delivery:route',NULL,NULL,NULL,'GET','/api/delivery-workbench',47,0,1,1,'查看发货工作台','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(43,'finance:workbench:view','查看财务工作台','API','finance','finance:route',NULL,NULL,NULL,'GET','/api/finance-workbench',54,0,1,1,'查看财务工作台','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(44,'finance:payment:create','登记付款','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/finance/payments',55,0,1,1,'登记付款','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(45,'finance:invoice-receipt:create','登记收票','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/finance/invoice-receipts',56,0,1,1,'登记收票','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(46,'finance:receipt:create','登记收款','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/finance/receipts',57,0,1,1,'登记收款','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(47,'finance:invoice:create','登记开票','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/finance/invoices',58,0,1,1,'登记开票','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(48,'finance:acceptance:create','登记承兑','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/finance/acceptances',59,0,1,1,'登记承兑','ACTIVE','2026-06-16 11:05:53','2026-06-16 11:05:53'),(49,'finance:rework-settlement:create','登记返工核销','BUTTON','finance','finance:route',NULL,NULL,NULL,'POST','/api/finance/rework-settlements',60,0,1,1,'登记返工核销','ACTIVE','2026-06-20 15:12:22','2026-06-20 15:12:22');
/*!40000 ALTER TABLE `permissions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `production_assignments`
--

DROP TABLE IF EXISTS `production_assignments`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `production_assignments` (
  `assignment_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sales_order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `instruction_sheet_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `embryo_detail_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `issued_by` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `merchandiser` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `loss_rate` decimal(10,4) NOT NULL,
  `total_shortage_qty` decimal(18,2) NOT NULL,
  `total_planned_input_qty` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `issued_at` timestamp NOT NULL,
  `loss_review_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '',
  PRIMARY KEY (`assignment_no`),
  KEY `idx_production_assignments_sales_order_no` (`sales_order_no`),
  KEY `idx_production_assignments_loss_review_no` (`loss_review_no`),
  CONSTRAINT `fk_production_assignments_sales_order` FOREIGN KEY (`sales_order_no`) REFERENCES `sales_orders` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `production_assignments`
--

LOCK TABLES `production_assignments` WRITE;
/*!40000 ALTER TABLE `production_assignments` DISABLE KEYS */;
/*!40000 ALTER TABLE `production_assignments` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `production_tasks`
--

DROP TABLE IF EXISTS `production_tasks`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `production_tasks` (
  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `sales_order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `merchandiser` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `shortage_qty` decimal(18,2) NOT NULL,
  `loss_rate` decimal(10,4) NOT NULL,
  `planned_input_qty` decimal(18,2) NOT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `process_reports_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `process_reworks_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `production_tasks`
--

LOCK TABLES `production_tasks` WRITE;
/*!40000 ALTER TABLE `production_tasks` DISABLE KEYS */;
/*!40000 ALTER TABLE `production_tasks` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `quality_inspections`
--

DROP TABLE IF EXISTS `quality_inspections`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `quality_inspections` (
  `inspection_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `warehouse_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `inspection_date` date NOT NULL,
  `received_qty` decimal(18,2) NOT NULL,
  `passed_qty` decimal(18,2) NOT NULL,
  `failed_qty` decimal(18,2) NOT NULL,
  `inspected_by` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`inspection_no`),
  KEY `idx_quality_inspections_task_status` (`task_no`,`status`),
  CONSTRAINT `fk_quality_inspections_task` FOREIGN KEY (`task_no`) REFERENCES `production_tasks` (`task_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `quality_inspections`
--

LOCK TABLES `quality_inspections` WRITE;
/*!40000 ALTER TABLE `quality_inspections` DISABLE KEYS */;
/*!40000 ALTER TABLE `quality_inspections` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `raw_material_purchase_records`
--

DROP TABLE IF EXISTS `raw_material_purchase_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `raw_material_purchase_records` (
  `purchase_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `purchase_date` date NOT NULL,
  `supplier_name` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `specification` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `quantity_pieces` int NOT NULL,
  `weight_kg` decimal(18,2) NOT NULL,
  `unit_price` decimal(18,2) NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`purchase_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `raw_material_purchase_records`
--

LOCK TABLES `raw_material_purchase_records` WRITE;
/*!40000 ALTER TABLE `raw_material_purchase_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `raw_material_purchase_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `receipt_records`
--

DROP TABLE IF EXISTS `receipt_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `receipt_records` (
  `receipt_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `related_invoice_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `receipt_date` date NOT NULL,
  `amount` decimal(18,2) NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`receipt_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `receipt_records`
--

LOCK TABLES `receipt_records` WRITE;
/*!40000 ALTER TABLE `receipt_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `receipt_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `rework_settlement_records`
--

DROP TABLE IF EXISTS `rework_settlement_records`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `rework_settlement_records` (
  `settlement_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `rework_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `task_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `report_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `process_type` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `finishing_sub_process` varchar(32) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `outsource_factory` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `batch_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `rework_qty` decimal(18,2) NOT NULL,
  `processing_fee` decimal(18,2) NOT NULL,
  `settlement_date` date NOT NULL,
  `settled_by` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `note` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`settlement_no`),
  UNIQUE KEY `rework_no` (`rework_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `rework_settlement_records`
--

LOCK TABLES `rework_settlement_records` WRITE;
/*!40000 ALTER TABLE `rework_settlement_records` DISABLE KEYS */;
/*!40000 ALTER TABLE `rework_settlement_records` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `role_permissions`
--

DROP TABLE IF EXISTS `role_permissions`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `role_permissions` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `role_code` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `permission_code` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_permissions_role_permission` (`role_code`,`permission_code`),
  KEY `idx_role_permissions_role_code` (`role_code`),
  KEY `idx_role_permissions_permission_code` (`permission_code`),
  CONSTRAINT `fk_role_permissions_permission` FOREIGN KEY (`permission_code`) REFERENCES `permissions` (`code`),
  CONSTRAINT `fk_role_permissions_role` FOREIGN KEY (`role_code`) REFERENCES `auth_roles` (`role_code`)
) ENGINE=InnoDB AUTO_INCREMENT=127 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `role_permissions`
--

LOCK TABLES `role_permissions` WRITE;
/*!40000 ALTER TABLE `role_permissions` DISABLE KEYS */;
INSERT INTO `role_permissions` VALUES (19,'ADMIN','account:menu'),(20,'ADMIN','account:route'),(22,'ADMIN','account:user:approve'),(24,'ADMIN','account:user:disable'),(68,'ADMIN','account:user:enable'),(66,'ADMIN','account:user:list'),(21,'ADMIN','account:user:pending:list'),(23,'ADMIN','account:user:reject'),(67,'ADMIN','account:user:update'),(1,'ADMIN','dashboard:menu'),(2,'ADMIN','dashboard:route'),(14,'ADMIN','delivery-order:create'),(96,'ADMIN','delivery:menu'),(97,'ADMIN','delivery:route'),(98,'ADMIN','delivery:workbench:view'),(104,'ADMIN','finance:acceptance:create'),(17,'ADMIN','finance:expense:approve'),(101,'ADMIN','finance:invoice-receipt:create'),(103,'ADMIN','finance:invoice:create'),(15,'ADMIN','finance:menu'),(100,'ADMIN','finance:payment:create'),(18,'ADMIN','finance:profit-share:view'),(102,'ADMIN','finance:receipt:create'),(125,'ADMIN','finance:rework-settlement:create'),(16,'ADMIN','finance:route'),(99,'ADMIN','finance:workbench:view'),(13,'ADMIN','inventory:inbound'),(10,'ADMIN','inventory:menu'),(12,'ADMIN','inventory:opening-batch:create'),(11,'ADMIN','inventory:route'),(31,'ADMIN','permission:tree:view'),(95,'ADMIN','production-assignment:create'),(92,'ADMIN','production-assignment:menu'),(93,'ADMIN','production-assignment:route'),(94,'ADMIN','production-assignment:workbench:view'),(7,'ADMIN','production-task:menu'),(9,'ADMIN','production-task:report-process'),(8,'ADMIN','production-task:route'),(30,'ADMIN','role:assign-permissions'),(28,'ADMIN','role:create'),(69,'ADMIN','role:delete'),(27,'ADMIN','role:list'),(25,'ADMIN','role:menu'),(26,'ADMIN','role:route'),(29,'ADMIN','role:update'),(5,'ADMIN','sales-order:create'),(3,'ADMIN','sales-order:menu'),(4,'ADMIN','sales-order:route'),(113,'BOSS','dashboard:menu'),(114,'BOSS','dashboard:route'),(118,'BOSS','production-assignment:create'),(115,'BOSS','production-assignment:menu'),(116,'BOSS','production-assignment:route'),(117,'BOSS','production-assignment:workbench:view'),(107,'CLERK','dashboard:menu'),(108,'CLERK','dashboard:route'),(112,'CLERK','delivery-order:create'),(109,'CLERK','delivery:menu'),(110,'CLERK','delivery:route'),(111,'CLERK','delivery:workbench:view'),(50,'FINANCE','dashboard:menu'),(51,'FINANCE','dashboard:route'),(124,'FINANCE','finance:acceptance:create'),(54,'FINANCE','finance:expense:approve'),(121,'FINANCE','finance:invoice-receipt:create'),(123,'FINANCE','finance:invoice:create'),(52,'FINANCE','finance:menu'),(120,'FINANCE','finance:payment:create'),(55,'FINANCE','finance:profit-share:view'),(122,'FINANCE','finance:receipt:create'),(126,'FINANCE','finance:rework-settlement:create'),(53,'FINANCE','finance:route'),(119,'FINANCE','finance:workbench:view'),(37,'MERCHANDISER','dashboard:menu'),(38,'MERCHANDISER','dashboard:route'),(39,'MERCHANDISER','production-task:menu'),(42,'MERCHANDISER','production-task:report-process'),(40,'MERCHANDISER','production-task:route'),(105,'MERCHANDISER','sales-order:menu'),(106,'MERCHANDISER','sales-order:route'),(32,'SALES','dashboard:menu'),(33,'SALES','dashboard:route'),(36,'SALES','sales-order:create'),(34,'SALES','sales-order:menu'),(35,'SALES','sales-order:route'),(43,'WAREHOUSE','dashboard:menu'),(44,'WAREHOUSE','dashboard:route'),(48,'WAREHOUSE','inventory:inbound'),(45,'WAREHOUSE','inventory:menu'),(47,'WAREHOUSE','inventory:opening-batch:create'),(46,'WAREHOUSE','inventory:route');
/*!40000 ALTER TABLE `role_permissions` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sales_orders`
--

DROP TABLE IF EXISTS `sales_orders`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sales_orders` (
  `order_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `customer_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `salesperson` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `lines_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `delivered_quantities_json` longtext COLLATE utf8mb4_unicode_ci NOT NULL,
  `planned_by` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `planning_note` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `planned_at` timestamp NULL DEFAULT NULL,
  `order_date` date DEFAULT NULL,
  `delivery_due_date` date DEFAULT NULL,
  `remark` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `actual_delivery_date` date DEFAULT NULL,
  `order_weight_kg` decimal(18,2) DEFAULT NULL,
  `order_amount` decimal(18,2) DEFAULT NULL,
  PRIMARY KEY (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sales_orders`
--

LOCK TABLES `sales_orders` WRITE;
/*!40000 ALTER TABLE `sales_orders` DISABLE KEYS */;
/*!40000 ALTER TABLE `sales_orders` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `sms_verification_codes`
--

DROP TABLE IF EXISTS `sms_verification_codes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `sms_verification_codes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `phone` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `scene` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `code_hash` varchar(128) COLLATE utf8mb4_unicode_ci NOT NULL,
  `expires_at` timestamp NOT NULL,
  `sent_at` timestamp NOT NULL,
  `consumed_at` timestamp NULL DEFAULT NULL,
  `failed_attempts` int NOT NULL,
  `purpose` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_sms_codes_phone_scene` (`phone`,`scene`,`sent_at`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `sms_verification_codes`
--

LOCK TABLES `sms_verification_codes` WRITE;
/*!40000 ALTER TABLE `sms_verification_codes` DISABLE KEYS */;
INSERT INTO `sms_verification_codes` VALUES (1,'13900000000','LOGIN','67a18b87f86bc68d9049dd48d73f79523fa016ffe7b23fccae881b2d6a54a537','2026-06-02 05:36:38','2026-06-02 05:31:38',NULL,0,'LOGIN'),(2,'18358597321','REGISTER','1b5b927d70ab4677f4c51f1880106464e950a628fab6b9089e9921b4510c8ddc','2026-06-02 11:36:34','2026-06-02 11:31:34','2026-06-02 11:31:45',0,'REGISTER'),(3,'18358597322','REGISTER','bcb4cbcba9e59d617acbdf2eea5e7500bacf493768821637d085866f8cb82b89','2026-06-02 11:37:43','2026-06-02 11:32:43','2026-06-02 11:32:51',0,'REGISTER'),(4,'13900000000','LOGIN','25028cbcee1cc3edc7aacab84b18f1126473ec06b3bc274577775d0f833c2553','2026-06-16 11:23:25','2026-06-16 11:18:25',NULL,0,'LOGIN'),(5,'13900000000','LOGIN','25611622a3da4b3249aea129cb5ff417a675e737768537eb896bbd82bc32b2b5','2026-06-16 11:25:15','2026-06-16 11:20:15',NULL,0,'LOGIN'),(6,'13900000000','LOGIN','35dd0649a4e153d5fd40b20e9ba4adb94fb7a0a049eefc4dac6a61b7a983b2ea','2026-06-16 11:26:15','2026-06-16 11:21:15','2026-06-16 11:21:15',0,'LOGIN'),(7,'13900000000','LOGIN','415cd4006ae2738b2af9d0263e62cbe20711c0080f8569027a6c66a6419e1932','2026-06-16 11:28:05','2026-06-16 11:23:05','2026-06-16 11:24:46',0,'LOGIN'),(8,'13900000001','REGISTER','2d8eef28b3de5833dc0eb213237d827b9ddfb26628ba981ecf0f6fa6e5d47c78','2026-06-20 15:31:03','2026-06-20 15:26:03',NULL,0,'REGISTER'),(9,'13900000098','REGISTER','990709c6242da3186c625fe07f190c0ed7d304650e9b99d9e9421ac4ced5f075','2026-06-20 15:32:09','2026-06-20 15:27:09',NULL,0,'REGISTER'),(10,'13900000001','REGISTER','2fdf276914348f74883515c7d44fa2759859df294eb92765ab6b1b5cfb52ed74','2026-06-20 15:32:30','2026-06-20 15:27:30','2026-06-20 15:27:30',0,'REGISTER'),(11,'13900000002','REGISTER','d1250334aa349285f463400fb25834c73dce42795cba5ddfaf89c1a3293b1a4b','2026-06-20 15:32:31','2026-06-20 15:27:31','2026-06-20 15:27:31',0,'REGISTER'),(12,'13900000003','REGISTER','1166e2aa392906f5a1ee759caf76085d13003dc6858f9adc55824e9a2ea7b1f1','2026-06-20 15:32:31','2026-06-20 15:27:31','2026-06-20 15:27:31',0,'REGISTER'),(13,'13900000004','REGISTER','fcba3c32e30148b4a0c5db6c0a2c8e738d2dcde3af690cf2db6a646dc31a00f1','2026-06-20 15:32:31','2026-06-20 15:27:31','2026-06-20 15:27:31',0,'REGISTER'),(14,'13900000005','REGISTER','fb2d03d5eebc0c8f1d7ba96d4d0a7fe0a66e1655b15037ea67426ba3640f3167','2026-06-20 15:32:31','2026-06-20 15:27:31','2026-06-20 15:27:32',0,'REGISTER'),(15,'13900000006','REGISTER','979a68260480ea6eeb26b62e919890dfb7e15880a0ad84ac8dcb14abde6c66c1','2026-06-20 15:32:32','2026-06-20 15:27:32','2026-06-20 15:27:32',0,'REGISTER'),(16,'13900000007','REGISTER','20d8ad1e412c048659935130edb7fb7b9f127cd019421d7f6e7b5a1e9bcfd13d','2026-06-20 15:32:32','2026-06-20 15:27:32','2026-06-20 15:27:32',0,'REGISTER');
/*!40000 ALTER TABLE `sms_verification_codes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `stock_ledger_entries`
--

DROP TABLE IF EXISTS `stock_ledger_entries`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `stock_ledger_entries` (
  `entry_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `item_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `warehouse_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `batch_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `qty_change` decimal(18,2) NOT NULL,
  `unit_cost` decimal(18,2) NOT NULL,
  `reference_type` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `reference_no` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  `created_at` timestamp NOT NULL,
  PRIMARY KEY (`entry_no`),
  KEY `idx_stock_ledger_batch_no` (`batch_no`),
  KEY `idx_stock_ledger_item_wh` (`item_code`,`warehouse_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `stock_ledger_entries`
--

LOCK TABLES `stock_ledger_entries` WRITE;
/*!40000 ALTER TABLE `stock_ledger_entries` DISABLE KEYS */;
/*!40000 ALTER TABLE `stock_ledger_entries` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_accounts`
--

DROP TABLE IF EXISTS `user_accounts`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_accounts` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `phone` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `password_hash` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL,
  `display_name` varchar(64) COLLATE utf8mb4_unicode_ci DEFAULT NULL,
  `status` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  `approved_at` timestamp NULL DEFAULT NULL,
  `disabled_at` timestamp NULL DEFAULT NULL,
  `created_at` timestamp NOT NULL,
  `last_login_at` timestamp NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_accounts_phone` (`phone`)
) ENGINE=InnoDB AUTO_INCREMENT=11 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_accounts`
--

LOCK TABLES `user_accounts` WRITE;
/*!40000 ALTER TABLE `user_accounts` DISABLE KEYS */;
INSERT INTO `user_accounts` VALUES (1,'13900000000','$2a$10$dcX./FDs9SXV6i0kq/BUSeN4uSEvnaDXQmLWYPjQcXDNkMARQuloO','系统管理员','ACTIVE','2026-06-01 16:32:00',NULL,'2026-06-01 16:32:00','2026-06-22 05:01:19'),(2,'18358597321','$2a$10$UM86ktYFmwCLjRhgAQXbauXOYNa67Eyt/o5cOmThirYJIYwAbao1i','测试2','DISABLED','2026-06-02 11:52:08','2026-06-16 11:08:01','2026-06-02 11:31:45','2026-06-16 11:06:40'),(3,'18358597322','$2a$10$fCfrB0xvU1/7h6KJVjI.p.1RJrUq9kAIpT2d9d/XYwzNVDGZaGwre','测试1','DISABLED','2026-06-02 11:36:02','2026-06-02 11:51:19','2026-06-02 11:32:51','2026-06-02 11:50:48'),(4,'13900000001','$2a$10$85CArPkvtr8By2DX8V4SR.rSbbJEfGIso9xomwT.35oUPteRqnbHC','测试管理员','ACTIVE','2026-06-20 15:27:31',NULL,'2026-06-20 15:27:30',NULL),(5,'13900000002','$2a$10$/VK8inAxqB0jJvspkpSei.J9FauJ3OQ3IrdHIdvnKuaqoaayh2iHy','测试销售','ACTIVE','2026-06-20 15:27:31',NULL,'2026-06-20 15:27:31',NULL),(6,'13900000003','$2a$10$ryAC4oWRJ12UnPkmuGjoX.CJBC5hQRoCy62h7Xt.gJiHm4hJippY.','测试跟单','ACTIVE','2026-06-20 15:27:31',NULL,'2026-06-20 15:27:31',NULL),(7,'13900000004','$2a$10$dv4sFUrYONnfu7EQKjoTkOYDIGJWK70AlA/7DR3a5QlFM4sgpQlQa','测试仓库','ACTIVE','2026-06-20 15:27:31',NULL,'2026-06-20 15:27:31',NULL),(8,'13900000005','$2a$10$dRKOc.NHICbsi0Pt8MFTXu7oluLYidadQZveRXd//IZs7KCOOSrg.','测试财务','ACTIVE','2026-06-20 15:27:32',NULL,'2026-06-20 15:27:32','2026-06-20 16:34:52'),(9,'13900000006','$2a$10$yHmQrC5ZIG.VXMYg/tRpyeWYgDvnhC5uJNH0D49NF5t8VIXCTjcsW','测试老板','ACTIVE','2026-06-20 15:27:32',NULL,'2026-06-20 15:27:32',NULL),(10,'13900000007','$2a$10$qpk/xpGi1WvO9Sp2IbT2UuTPLi57c8o9c3w3I3.1ngW.LuRMTzJli','测试理单员','ACTIVE','2026-06-20 15:27:32',NULL,'2026-06-20 15:27:32',NULL);
/*!40000 ALTER TABLE `user_accounts` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_roles`
--

DROP TABLE IF EXISTS `user_roles`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_roles` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `role_code` varchar(32) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_roles_user_role` (`user_id`,`role_code`),
  KEY `fk_user_roles_role` (`role_code`),
  CONSTRAINT `fk_user_roles_role` FOREIGN KEY (`role_code`) REFERENCES `auth_roles` (`role_code`),
  CONSTRAINT `fk_user_roles_user` FOREIGN KEY (`user_id`) REFERENCES `user_accounts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=28 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_roles`
--

LOCK TABLES `user_roles` WRITE;
/*!40000 ALTER TABLE `user_roles` DISABLE KEYS */;
INSERT INTO `user_roles` VALUES (1,1,'ADMIN'),(20,2,'FINANCE'),(19,3,'FINANCE'),(21,4,'ADMIN'),(22,5,'SALES'),(23,6,'MERCHANDISER'),(24,7,'WAREHOUSE'),(25,8,'FINANCE'),(26,9,'BOSS'),(27,10,'CLERK');
/*!40000 ALTER TABLE `user_roles` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_warehouse_scopes`
--

DROP TABLE IF EXISTS `user_warehouse_scopes`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_warehouse_scopes` (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `user_id` bigint NOT NULL,
  `warehouse_code` varchar(64) COLLATE utf8mb4_unicode_ci NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_warehouse_scope` (`user_id`,`warehouse_code`),
  CONSTRAINT `fk_user_warehouse_scope_user` FOREIGN KEY (`user_id`) REFERENCES `user_accounts` (`id`)
) ENGINE=InnoDB AUTO_INCREMENT=17 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_warehouse_scopes`
--

LOCK TABLES `user_warehouse_scopes` WRITE;
/*!40000 ALTER TABLE `user_warehouse_scopes` DISABLE KEYS */;
INSERT INTO `user_warehouse_scopes` VALUES (16,2,'WH-FG');
/*!40000 ALTER TABLE `user_warehouse_scopes` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Dumping routines for database 'textile_erp'
--
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-06-22 13:10:07
