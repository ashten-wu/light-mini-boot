# Light Mini Boot

## 项目简介

`light-mini-boot` 是一个基于 `Spring Boot 2.5.6`、`Java 8`、`Maven` 的多模块后端脚手架项目，当前已经集成了认证授权、MyBatis-Plus 基础封装、分页查询、数据权限、Redis、文件上传、文档导出以及代码生成等能力。

默认启动模块为 `light-admin`，本地运行时的主要约定如下：

- 服务端口：`8083`
- 上下文路径：`/light`
- 默认环境：`local`
- 接口文档：`http://localhost:8083/light/doc.html`

## 项目结构

```text
light-mini-boot
├─ pom.xml
├─ light-admin
├─ light-system
├─ light-generator
└─ light-common
   ├─ light-common-core
   ├─ light-common-satoken
   ├─ light-common-redis
   ├─ light-common-mybatis
   ├─ light-common-web
   ├─ light-common-document
   └─ light-common-mqtt
```

各模块职责：

- `light-admin`：启动类、Swagger 配置、运行入口
- `light-system`：当前业务模块，包含 `controller`、`service`、`mapper`、`entity`、`pojo`
- `light-generator`：基于 MyBatis-Plus Generator 与 Freemarker 的代码生成模块
- `light-common-core`：统一返回、基础 DTO/VO、异常、工具类、校验分组
- `light-common-mybatis`：基础实体、基础 Service、分页、查询封装、自动填充、数据权限
- `light-common-web`：MVC 配置、全局异常、请求工具、微信相关配置
- `light-common-document`：Excel / Word / PDF 导出
- `light-common-redis`、`light-common-satoken`、`light-common-mqtt`：基础中间件集成

## 启动方式

1. 准备 `MySQL` 和 `Redis`
2. 修改 `light-admin/src/main/resources/application-local.yml`
3. 启动 `light-admin` 中的 `com.ash.Application`

常用约定：

- Token 请求头：`Authorization`
- 上传大小限制：单文件 `10MB`，请求总大小 `20MB`
- `application-local.yml` 中的数据库、Redis、OSS、微信等配置需要替换成自己的环境参数

## 登录与会话机制

项目登录能力主要由下面几部分组成：

- `AuthLoginController`：对外暴露登录、注销、切换角色接口
- `AuthLoginServiceImpl`：处理账号登录、微信登录、扫码登录、绑定登录等业务逻辑
- `LoginHelper`：统一封装 Sa-Token 登录对象读写
- `SaTokenCoustomConfig`：注册全局鉴权过滤器和 Redis 会话存储
- `LoginSuccessListener`：登录成功后更新用户最后登录时间

### 登录校验总入口

项目通过 `SaServletFilter` 对所有请求做统一登录校验：

- 默认拦截全部请求
- 放行路径来自 `lightProperties.getWeb().getIgnorePath()`
- 受保护接口统一执行 `StpUtil.checkLogin()`
- 每次请求会调用 `StpUtil.renewTimeout(...)` 做续期
- 未登录时统一返回 `R.error(R.UNAUTHORIZED, e.getMessage())`

这意味着：

- 登录成功后，后续请求只需要携带 `Authorization` 对应的 token
- 业务代码一般不直接判断 token 是否存在，而是依赖 Sa-Token 全局过滤器

### 账号密码登录流程

账号密码登录入口是：

- `GET /auth/login/getPublicKey`
- `GET /auth/login/getLoginCode`
- `POST /auth/login/account`

推荐理解为下面这条链路：

1. 前端先调用 `getPublicKey`，按需同时获取 RSA 公钥和验证码
2. 如果开启验证码校验，再用返回的 `uuid` + `code` 参与登录
3. 前端把密码用公钥加密后提交到 `/auth/login/account`
4. 服务端校验验证码
5. 服务端根据账号查询用户
6. 如果密码是加密传输，则先解密
7. 使用 `BCrypt.checkpw` 校验密码
8. 调用 `doLogin` 组装 `LoginUser` 并执行 Sa-Token 登录
9. 发布 `LoginSuccessEvent`
10. `LoginSuccessListener` 更新用户最后登录时间

其中 `AccountLoginParam` 的关键参数有：

- `account`：账号
- `password`：密码
- `uuid`：和公钥/验证码配套使用的唯一标识
- `code`：验证码
- `isCheckCode`：是否启用验证码校验
- `isEncrypt`：密码是否经过 RSA 加密
- `deviceType`：登录设备类型，默认 `pc`

### 微信登录流程

项目当前支持三种微信相关登录链路：

1. 小程序授权登录 `POST /auth/login/weixin`
2. 微信绑定并登录 `POST /auth/login/bindingWeixin`
3. 微信开放平台扫码登录 `POST /auth/login/weixinScan`

#### 小程序授权登录

流程如下：

1. 前端传入 `loginCode`
2. 服务端通过 `WxMaUserService.getSessionInfo` 换取 `openid`
3. 根据 `openid` 查询本地用户
4. 如果未绑定账号，则抛出“微信没有绑定账号”
5. 已绑定则执行 `doLogin`
6. 发布登录成功事件

#### 微信绑定并登录

流程如下：

1. 前端传入 `loginCode` 和 `phoneCode`
2. 服务端先通过 `phoneCode` 获取手机号
3. 再通过 `loginCode` 获取 `openid`
4. 如果手机号未注册，则自动创建用户并绑定 `openid`
5. 如果手机号已注册，则把该用户与 `openid` 绑定
6. 执行 `doLogin`
7. 发布登录成功事件

#### 微信扫码登录

流程如下：

1. 前端先调用 `buildAuthorizationUrl(state)` 生成微信扫码授权地址
2. 用户扫码完成后，前端拿到 `code` 和 `state`
3. 前端调用 `/auth/login/weixinScan`
4. 服务端用 `code` 向微信开放平台换取 `access_token` 和 `openid`
5. 如果本地没有该 `openid` 对应的用户，则继续请求微信用户信息并自动注册
6. 执行 `doLogin`
7. 发布登录成功事件

`WxLoginParam`、`WxScanLoginParam` 中也都带有 `deviceType`，分别默认：

- 小程序登录：`xcx`
- 扫码登录：`social`

### 注销与角色切换

当前还提供两个和登录态紧密相关的能力：

- `POST /auth/logout`：注销当前 token
- `POST /auth/logout/{userId}`：注销指定用户的所有登录态
- `PUT /auth/chooseRole/{roleId}`：切换当前登录角色

角色切换的实现方式不是重新登录，而是：

1. 读取当前 `LoginUser`
2. 查询新的 `LoginRole`
3. 写回 token session 中的 `LoginUser.currentRole`

所以切换角色后，token 本身不变，变化的是 token session 里的登录对象内容。

## 通用开发基座

这一套脚手架的核心并不是控制器模板，而是 `light-common-mybatis` 里已经封装好的“实体 + 查询 + Service + 查询后处理”模型。新业务通常都围绕下面几类基类来扩展。

### BaseEntity

`BaseEntity` 是所有业务实体的父类，当前统一包含：

- `id`：主键，`IdType.ASSIGN_ID`
- `createTime`、`createBy`
- `updateTime`、`updateBy`
- `deleted`：逻辑删除标记

配合 `CoustomFillHandler` 使用时，插入和更新会自动填充创建人、修改人、时间等公共字段；删除使用的是 MyBatis-Plus 逻辑删除。

推荐写法：

```java
public class User extends BaseEntity {

    private String name;

    private String account;

    private String phone;
}
```

适用场景：

- 所有需要标准审计字段的业务表
- 需要统一主键策略和逻辑删除策略的实体

### BaseService 与 BaseServiceImpl

`BaseService<T, D, V, Q>` 和 `BaseServiceImpl<M, T, D, V, Q>` 是项目里最重要的 CRUD 基座。

泛型含义：

- `T`：Entity，必须继承 `BaseEntity`
- `D`：DTO，通常继承 `BaseDTO`
- `V`：VO，通常继承 `BaseVO`
- `Q`：Query，必须继承 `PageQuery`
- `M`：Mapper

`BaseServiceImpl` 已经内置了这些能力：

- `add(dto)`：新增
- `updateById(dto)`：按主键更新
- `removeById(id)`：逻辑删除
- `getById(id)`：按主键查询
- `page(query)`：分页查询，返回 `PageData<V>`
- `list(query)`：列表查询
- `handleQueryWrapper(query)`：根据 `@Query` 自动拼装 `QueryWrapper`
- `afterQueryHandler(...)`：将 Entity 转换为 VO

同时还预留了完整的钩子方法，便于插入业务逻辑：

- `beforeAddOrUpdateHandler`：用于新增、更新前的实体处理。优先级最高。
- `beforeAddHandler`：用于新增前的实体处理。
- `beforeUpdateHandler`：用于更新前的实体处理。
- `afterAddHandler`：用于新增后的处理。
- `afterUpdateHandler`：用于更新后的处理。
- `beforeDeleteHandler`：用于删除前的处理。
- `afterDeleteHandler`：用于删除后的处理。
- `afterQueryHandler`：用户查询后处理。

典型写法如下：

```java
@Service
public class UserServiceImpl
        extends BaseServiceImpl<UserMapper, User, UserDTO, UserVO, UserQuery>
        implements UserService {

    @Override
    public UserDTO beforeAddHandler(UserDTO dto) {
        // 新增前校验或补数据
        return dto;
    }

    @Override
    public void afterAddHandler(User entity, UserDTO dto) {
        // 新增成功后处理关联表
    }

    @Override
    public UserVO afterQueryHandler(User entity) {
        UserVO vo = super.afterQueryHandler(entity);
        // 查询后补充扩展字段
        return vo;
    }
}
```

开发建议：

- 简单单表 CRUD，优先直接继承 `BaseServiceImpl`
- DTO 到 Entity 的字段拷贝默认已处理，只有特殊逻辑时再重写 `dtoToEntityForAdd` / `dtoToEntityForUpdate`
- 关联表写入、密码加密、唯一性校验等，优先放在前后置钩子中

### DTO 与 `@EntityField`

`BaseServiceImpl` 在新增和更新时，会根据 DTO 字段上的 `@EntityField` 决定哪些属性允许复制到 Entity。

`@EntityField` 关键属性：

- `addAble`：是否允许新增时写入
- `updateAble`：是否允许更新时写入
- `addRequired`：新增是否必填
- `updateRequired`：更新是否必填

示例：

```java
public class UserDTO extends BaseDTO {

    @EntityField
    private String name;

    @EntityField(updateAble = false)
    private String account;
}
```

上面的含义是：

- `name` 在新增和更新时都可以写入实体
- `account` 只允许新增时写入，更新时不会覆盖实体字段

### PageQuery 与 `@Query`

所有查询对象统一继承 `PageQuery`，基础字段如下：

- `curPage`：当前页，默认 `1`
- `pageSize`：每页大小，默认 `-1`

业务查询字段使用 `@Query` 声明后，`BaseServiceImpl.handleQueryWrapper` 会自动拼接条件。当前支持：

- `EQ`、`NE`
- `LIKE`、`LEFT_LIKE`、`RIGHT_LIKE`
- `GT`、`GE`、`LT`、`LE`
- `IN`、`NOT_IN`
- `IS_NULL`、`NOT_NULL`
- `BETWEEN`

常见写法：

```java
public class UserQuery extends PageQuery {

    @Query
    private String name;

    @Query
    private String account;

    @Query(column = "create_time", expression = ExpressionEnum.BETWEEN)
    private Date beginDate;

    @Query(column = "create_time", expression = ExpressionEnum.BETWEEN)
    private Date endDate;
}
```

说明：

- `column` 为空时，会自动把 Java 字段名转成下划线列名
- `BETWEEN` 通常成对出现，项目里生成器也会默认生成 `beginDate` / `endDate`
- 分页查询请调用 `page(query)`，纯列表查询请调用 `list(query)`；虽然 `pageSize` 默认是 `-1`，但分页接口仍建议显式传入页大小

### PageData

`PageData<T>` 是统一分页返回对象，包含：

- `list`：当前页数据
- `total`：总记录数
- `pages`：总页数

常见用法：

```java
PageData<UserVO> pageData = userService.page(query);
```

返回结构示例：

```json
{
  "list": [],
  "total": 0,
  "pages": 0
}
```

如果需要手工组装分页结果，可以使用：

- `PageData.emptyData()`
- `PageData.data(list, total, pages)`
- `PageData.data(iPage)`

### BaseQueryHandler 与 BaseQueryHandlerImpl

当默认的 Entity -> VO 拷贝不够用时，可以引入查询后处理器。
这两个类用于“查询结果后置处理”。适合以下场景：

- VO 不是简单的实体字段拷贝
- 查询结果要补字典标签、文件 URL、统计字段、关联对象
- 同一份 Entity 在不同场景下需要不同 VO 组装逻辑

`BaseQueryHandler<T, V>` 提供两个入口：

- `process(T entity)`
- `process(List<T> entityList)`

`BaseQueryHandlerImpl<T, V>` 已经实现了默认的拷贝逻辑，通常只需要继承它并补充自己的附加字段处理即可。

示例：

```java
@Component
public class UserQueryHandler extends BaseQueryHandlerImpl<User, UserVO> {

    @Override
    public UserVO process(User entity) {
        UserVO vo = super.process(entity);
        // 补充头像、角色等扩展信息
        return vo;
    }
}
```

然后在 Service 中使用：

```java
public PageData<UserVO> pageUser(UserQuery query) {
    return this.page(query, UserQueryHandler.class);
}
```

适用场景：

- 需要把附件、字典、角色、子表等额外信息组装进 VO
- 同一个实体在不同场景下需要不同的返回结构

说明：

- 如果传入的处理器已经被 Spring 管理，`BaseServiceImpl` 会优先从容器中获取
- 如果没有注册成 Bean，也会尝试直接反射实例化

### 什么时候该覆写，什么时候该新建 QueryHandler

优先覆写 `afterQueryHandler` 的场景：

- 当前实体只有一种输出形态
- 组装逻辑和当前 `Service` 强相关
- 单条和列表都共用同一套补充逻辑

优先新建 `BaseQueryHandler` 的场景：

- 同一实体在不同接口中需要不同 VO 展示策略
- 希望把“查询结果组装”从 `Service` 中拆出来复用
- 希望通过 `getById/list/page(query, handlerClass)` 按场景切换展示逻辑

### LoginHelper 使用详解

`LoginHelper` 是项目对 `StpUtil` 的一层业务封装，核心目标是统一管理“当前登录用户完整对象”。

和直接使用 `StpUtil` 相比，它额外做了两件事：

1. 把完整的 `LoginUser` 对象放进 token session
2. 把常用字段作为 Sa-Token extra 信息保存，便于快速读取

#### login

登录的标准入口：

```java
SaLoginModel model = new SaLoginModel()
        .setDevice(deviceType)
        .setIsLastingCookie(false)
        .setIsWriteHeader(false);

LoginUser loginUser = userService.getLoginUser(user);
LoginHelper.login(loginUser, model);
```

`LoginHelper.login` 内部做的事情：

1. 调用 `StpUtil.login(loginUser.getUserId(), model)`
2. 把 `userId`、`userName`、`deptId`、`deptName` 写入 extra
3. 读取当前 token 值并回填到 `loginUser.token`
4. 把完整的 `LoginUser` 放入 `StpUtil.getTokenSession()`

因此登录成功后，返回给前端的 `LoginUser` 里已经带有 token。

#### getLoginUser

获取当前请求的完整登录对象：

```java
LoginUser loginUser = LoginHelper.getLoginUser();
```

适合这些场景：

- 需要拿当前用户的角色、菜单、头像、部门、当前角色等完整信息
- 数据权限、自动填充、业务审计等逻辑中读取当前登录人

还支持按 token 获取：

```java
LoginUser loginUser = LoginHelper.getLoginUser(token);
```

这个能力适合：

- 管理后台按 token 查询会话信息
- 需要处理指定 token 对应登录用户的场景

#### setLoginUser

当登录对象内容发生变化时，可以把新对象重新写回当前 token session：

```java
LoginUser loginUser = LoginHelper.getLoginUser();
loginUser.setCurrentRole(newRole);
LoginHelper.setLoginUser(loginUser);
```

当前项目里这个能力主要用在：

- 切换角色 `chooseRole`
- 用户资料变化后刷新当前会话信息

例如 `UserServiceImpl.getNewLoginUser()` 中，就会重新构造最新的 `LoginUser`，再调用 `LoginHelper.setLoginUser(newLoginUser)` 覆盖当前 session。

#### 常用快捷方法

`LoginHelper` 还提供了几个快捷读取方法：

- `getUserId()`
- `getUsername()`
- `getDeptId()`
- `getDeptName()`
- `isAdmin()`

示例：

```java
Long userId = LoginHelper.getUserId();
String username = LoginHelper.getUsername();
boolean admin = LoginHelper.isAdmin();
```

`isAdmin()` 的判定规则是：

- 用户 ID 等于系统管理员 ID，或者
- 当前角色编码等于管理员角色编码

所以如果你的业务权限是跟“当前角色”绑定的，切换角色后再调用 `isAdmin()`，结果会跟随新的 `currentRole` 变化。

#### 使用建议

- 业务代码优先使用 `LoginHelper`，而不是直接在各处散落调用 `StpUtil`
- 需要完整登录对象时，用 `getLoginUser()`
- 只需要当前用户 ID、用户名等轻量字段时，用快捷方法即可
- 修改当前登录角色、菜单、头像、权限后，记得调用 `setLoginUser(...)` 刷新 session
- 写数据权限、自动填充、导出审计等公共逻辑时，统一从 `LoginHelper` 取当前人信息

## 各模块工具类使用说明

除了上面的基础基座和登录封装，项目中还内置了不少可以直接复用的工具类。下面按模块说明常用工具、典型场景和推荐用法。

### light-common-core

#### CommonUtil

`CommonUtil` 目前主要提供：

- `getAllFieldsIncludingParents(Class<?>)`

作用：

- 获取当前类及其父类中的所有非静态字段
- 项目里主要被 `BaseServiceImpl` 用来扫描 DTO、Entity、Query 字段

适用场景：

- 自定义反射处理
- 需要连同父类字段一起做统一扫描

示例：

```java
Field[] fields = CommonUtil.getAllFieldsIncludingParents(UserDTO.class);
```

#### ThenerUtil

`ThenerUtil` 是一个比较工具，当前主要提供两个 `compareFields` 方法。

作用：

- 比较两个 `Comparable` 值的大小
- 或者通过反射比较对象中两个字段的大小

项目里的主要用途：

- `BaseServiceImpl` 在处理 `BETWEEN` 查询时自动判断开始值和结束值的顺序

示例：

```java
boolean result = ThenerUtil.compareFields(beginDate, endDate);
```

#### CaptchaUtil

`CaptchaUtil` 是底层验证码生成工具，主要能力：

- `getImage()`：生成验证码图片
- `getCode()`：获取验证码文本
- `getBase64(image)`：转成前端可直接展示的 `base64`

当前项目里通常不直接用它，而是通过 `VerifyCodeUtil` 统一封装验证码生成和 Redis 存储。

如果只想单独生成验证码图片，也可以直接使用：

```java
CaptchaUtil captchaUtil = new CaptchaUtil();
BufferedImage image = captchaUtil.getImage();
String code = captchaUtil.getCode();
String base64 = CaptchaUtil.getBase64(image);
```

#### ImageUtil

`ImageUtil` 是一个 Spring Bean，当前最实用的方法是：

- `buildAvatarImage4Text(String text)`

作用：

- 根据传入文字生成一张临时头像图片
- 背景颜色随机，文字白色居中
- 文件默认落在上传目录下的 `temp` 目录

当前项目里的典型用法：

- 微信注册用户时，自动生成默认头像

示例：

```java
@Autowired
private ImageUtil imageUtil;

File avatar = imageUtil.buildAvatarImage4Text("张");
```

#### AudioUtil

`AudioUtil` 目前提供：

- `getDuration(InputStream input)`

作用：

- 读取音频输入流并解析音频时长
- 返回值是秒数

适用场景：

- 文件上传后解析音频长度
- 语音、录音类业务统计时长

示例：

```java
Double duration = AudioUtil.getDuration(inputStream);
```

#### UploadFile / UploadFile2Local / UploadFile2Remote

上传能力通过 `UploadFile` 统一抽象，实际实现由 `UploadFileConfig` 根据配置自动决定：

- `enableRemote=false`：使用 `UploadFile2Local`
- `enableRemote=true`：使用 `UploadFile2Remote`

推荐用法不是手动 `new` 实现类，而是直接注入 `UploadFile`：

```java
@Autowired
private UploadFile uploadFile;

String url = uploadFile.upload(file);
```

支持的上传入口：

- `upload(InputStream in, String fileName)`
- `upload(File file)`
- `upload(MultipartFile file)`

说明：

- 本地上传返回的是相对路径
- OSS 上传返回的是远程文件地址
- 路径默认按 `年/月/日/uuid.后缀` 规则生成

### light-common-web

#### RequestUtil

`RequestUtil` 用来从当前请求中拼装域名和文件访问前缀，主要方法有：

- `getDomainNginx(HttpServletRequest request)`
- `getViewPrefix()`

作用：

- 在 Nginx 反向代理场景下正确识别 `http` / `https`
- 生成文件预览地址前缀

当前项目里的典型用法：

- `FileInfoVO` 会用 `RequestUtil.getViewPrefix()` 自动把相对文件地址转成完整可访问 URL

示例：

```java
String viewPrefix = RequestUtil.getViewPrefix();
String fileUrl = viewPrefix + "2025/04/17/test.png";
```

使用前提：

- Nginx 需要透传 `X-Forwarded-Proto`

### light-common-redis

#### RedisCache

`RedisCache` 是项目统一的 Redis 操作工具，已经封装成 Spring Bean，可直接注入。

常用场景：

- 登录验证码缓存
- 临时密钥缓存
- 导出进度缓存
- 业务临时状态缓存

最常用的几组方法：

- Key 操作：`delete`、`hasKey`、`expire`、`keys`
- String 操作：`set`、`get`、`multiGet`、`incrBy`
- Hash 操作：`hPut`、`hGet`、`hGetAll`
- List 操作：`lLeftPush`、`lRightPush`、`lRange`
- Set 操作：`sAdd`、`sIsMember`、`setMembers`
- ZSet 操作：`zAdd`、`zRange`、`zScore`
- Map 辅助：`setMap`、`getMap`

推荐使用示例：

```java
@Autowired
private RedisCache redisCache;

redisCache.set("login:code:123", "9527", 3, TimeUnit.MINUTES);
String code = (String) redisCache.get("login:code:123");
```

如果要缓存一个 Map：

```java
Map<String, Object> keyMap = new HashMap<>();
keyMap.put("publicKey", publicKey);
keyMap.put("privateKey", privateKey);
redisCache.setMap("login:rsa:uuid", keyMap, 3, TimeUnit.MINUTES);
```

### light-common-document

这个模块主要提供 Excel、Word、PDF 三类文档能力。

#### CommonExcelExport

`CommonExcelExport` 适合一次性把全部数据写出成 Excel。

特点：

- 基于 EasyExcel
- 自动生成主标题、副标题（导出人）
- 自动设置表头和内容样式

示例：

```java
ExcelExport excelExport = new CommonExcelExport();
excelExport.export(out, "用户数据", "用户数据", datas, UserExcel.class, loginUser);
```

适合场景：

- 数据量不大
- 一次查询后直接导出

#### CommonPageExcelExport

`CommonPageExcelExport<T>` 适合大数据量分页导出。

标准使用步骤：

1. `build(...)`
2. 循环分页查询并 `export(datas)`
3. 最后 `finish()`

示例：

```java
CommonPageExcelExport<UserExcel> pageExcelExport = new CommonPageExcelExport<>();
pageExcelExport.build(out, "用户数据", "用户数据", UserExcel.class, exportUser);
pageExcelExport.export(page1);
pageExcelExport.export(page2);
pageExcelExport.finish();
```

当前项目里的真实用法可以参考 `UserExportExcel`。

#### CommonTemplateExcelExport

`CommonTemplateExcelExport` 是模板导出扩展点，目前类已经预留，但 `export(...)` 还没有实际实现。

说明：

- 如果后续要做“按现成 Excel 模板填充导出”，可以优先在这个类里扩展
- 当前不要把它当作已完成能力使用

#### SimpleWordWriter

`SimpleWordWriter` 用于把数据填充到 Word 模板中，底层使用 `poi-tl`。

支持的写法：

- `writeWord(String wordFilePath, InputStream templateIn, Map<String, Object> data)`
- `writeWord(OutputStream wordOs, InputStream templateIn, Map<String, Object> data)`
- `writeWord(String wordFilePath, InputStream templateIn, Object data)`

示例：

```java
Map<String, Object> data = new HashMap<>();
data.put("name", "张三");
data.put("date", "2026-04-02");

SimpleWordWriter.writeWord(wordPath, templateInputStream, data);
```

适合场景：

- 合同、通知书、报告等模板型 Word 生成

#### WordToPdfUtil

`WordToPdfUtil` 用于把 Word 转成 PDF，底层依赖 Aspose Words。

支持的写法：

- `wordToPdf(String wordPath, String pdfPath)`
- `wordToPdf(String wordPath, OutputStream pdfOs)`
- `wordToPdf(InputStream docInputStream, String pdfPath)`

示例：

```java
WordToPdfUtil.wordToPdf("D:/Test/test.docx", "D:/Test/test.pdf");
```

使用说明：

- 转换前会读取 `license/license.xml`
- 如果凭证加载失败，会抛出证书相关异常

#### SimplePdfUtil

`SimplePdfUtil` 用于快速生成简单 PDF。

当前已经提供：

- `writeSimplePdf(String filePath, String textContent)`：写简单文本
- `createTablePdf(String filePath)`：生成带标题和表格的 PDF 示例

示例：

```java
SimplePdfUtil.writeSimplePdf("E:/upload/temp/test.pdf", "支持中文、英文、数字混排");
```

说明：

- 内部已经处理了中文字体加载
- 更复杂的排版可以在这个类基础上继续扩展

### light-common-satoken

这个模块中最核心的工具类是 `LoginHelper`，上文“LoginHelper 使用详解”已经单独说明。日常业务里，登录态相关操作优先复用它，不建议直接散落使用 `StpUtil`。

### light-common-mybatis

这个模块更偏基础框架封装，常用能力已经在上文说明过，主要包括：

- `BaseService` / `BaseServiceImpl`
- `BaseQueryHandler` / `BaseQueryHandlerImpl`
- `PageQuery` / `PageData`
- `DataPermission` / `DataColunm`

另外还有两个运行时自动生效的辅助处理器：

- `CoustomFillHandler`：自动填充创建人、修改人、创建时间、更新时间、逻辑删除标记
- `CoustomDataPermissionHandler`：根据 `@DataPermission` 自动拼接数据权限 SQL 条件

这两个类通常不需要业务层手动调用，更多是“配置好即可生效”的基础设施。

### light-system

#### VerifyCodeUtil

`VerifyCodeUtil` 是登录验证码的上层封装，内部组合了 `CaptchaUtil` 和 `RedisCache`。

主要方法：

- `buildVerifyCode(String uuid)`：生成验证码图片并缓存验证码
- `checkVerifyCode(String uuid, String nowCode)`：校验验证码，校验后立即删除缓存

典型用法：

```java
Map<String, String> codeMap = verifyCodeUtil.buildVerifyCode(uuid);
verifyCodeUtil.checkVerifyCode(uuid, inputCode);
```

返回内容通常包含：

- `image`：base64 验证码图片
- `code`：验证码文本

说明：

- 当前实现会把验证码文本也返回出去，这更适合调试或内网场景
- 正式对外场景如果不希望前端拿到明文验证码，可以后续再收敛返回结构

#### CryptionUtil

`CryptionUtil` 是登录密码 RSA 加解密工具。

主要方法：

- `buildRsaPublicKey(String uuid)`：生成公私钥对，把私钥缓存到 Redis，只把公钥返回前端
- `decryptRsaPassword(String enPassword, String uuid)`：根据 `uuid` 取回私钥并解密密码

典型流程：

1. 前端先请求公钥
2. 前端用公钥加密密码
3. 服务端登录时调用 `decryptRsaPassword(...)`

示例：

```java
Map<String, String> keyMap = cryptionUtil.buildRsaPublicKey(uuid);
String password = cryptionUtil.decryptRsaPassword(encryptedPassword, uuid);
```

说明：

- 密钥默认缓存 `3` 分钟
- 解密成功后会删除缓存中的密钥，避免重复使用

#### AsyncExportExcelUtil

`AsyncExportExcelUtil` 是异步 Excel 导出的辅助工具，负责：

- 保存导出进度
- 查询导出进度
- 下载导出文件
- 清理临时目录

主要方法：

- `saveProgress(...)`
- `saveCompleteProgress(...)`
- `getProgress(...)`
- `downLoadExcel(...)`
- `deleteExcelDir(...)`

当前项目里的典型实现就是 `UserExportExcel`。

#### AsyncExportExcel 接口

`AsyncExportExcel<Q extends PageQuery>` 定义了异步导出的统一约定：

- `asyncExport(Q query)`
- `getProgress(String taskId)`
- `downLoadExcel(HttpServletResponse response, String taskId)`

并约定了三种状态：

- `RUNNING_FLAG`
- `FINISH_FLAG`
- `FIAL_FLAG`

如果后续还有别的模块要做异步导出，推荐直接实现这个接口。

#### UserExportExcel

`UserExportExcel` 是异步导出的完整示例实现，里面串起了：

- `UserService` 分页查询
- `CommonPageExcelExport` 分页写 Excel
- `AsyncExportExcelUtil` 记录进度与下载
- `TaskExecutor` 异步执行

如果后续新增比如角色导出、菜单导出、订单导出，推荐直接参考这个类复制改造。

### light-admin

`light-admin` 里没有额外业务工具类，但有两个测试类可以直接作为文档能力的使用示例：

- `WordUtilTest`：演示 `WordToPdfUtil.wordToPdf(...)`
- `PdfUtilTest`：演示 `SimplePdfUtil.writeSimplePdf(...)`

### light-generator

`light-generator` 的核心工具类就是 `Generator`，上文“light-generator 自动生成代码”已经详细说明。日常使用时，直接运行 `com.ash.generator.Generator` 即可，不需要再自己封装额外入口。

## 数据权限：DataColunm 与 DataPermission

项目已经在 `MyBatisPlusConfig` 中注册了 `DataPermissionInterceptor`，底层处理器是 `CoustomDataPermissionHandler`。也就是说，数据权限能力已经全局接入，只需要在具体 `Mapper` 方法上加注解即可生效。

### DataPermission 注解

`@DataPermission` 用在 Mapper 方法上，作用是声明“这个查询要自动附加哪些数据权限条件”。

属性说明：

- `value`：一个或多个 `DataColunm`
- `joinStr`：多个条件之间的连接方式，支持 `AND` / `OR`
- `enable`：是否启用，默认 `true`

### DataColunm 注解

`@DataColunm` 用来描述单个数据权限字段，当前属性如下：

- `field`：从 `LoginUser` 中读取的 Java 字段名，默认 `deptId`
- `colunm`：拼接到 SQL 中的数据库列名，默认 `dept_id`
- `operator`：SQL 操作符，默认 `EQUAL`

当前支持的操作符：

- `EQUAL`
- `NOT_EQUAL`
- `GREATER_THAN`
- `LESS_THAN`
- `GREATER_THAN_OR_EQUAL`
- `LESS_THAN_OR_EQUAL`
- `LIKE`
- `NOT_LIKE`

注意：

- 这里的注解名称和属性名目前代码里就是 `DataColunm` / `colunm`
- 当前处理器明确写了“不支持 `IN` 查询”
- 处理器会从 `LoginHelper.getLoginUser()` 中取当前登录用户，再按 `field` 反射取值
- 如果当前用户不存在，或者字段值为空，则不会追加该权限条件

### 使用示例

```java
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    @DataPermission({
            @DataColunm(field = "userId", colunm = "create_by"),
            @DataColunm(field = "userType", colunm = "user_type")
    })
    List<Order> selectOrderList(@Param("query") OrderQuery query);
}
```

上面的效果可以理解为在原 SQL `where` 条件后继续追加：

```sql
and create_by = 当前登录用户.userId
and user_type = 当前登录用户.userType
```

如果要改成 `OR` 连接：

```java
@DataPermission(
        value = {
                @DataColunm(field = "userId", colunm = "create_by"),
                @DataColunm(field = "deptId", colunm = "dept_id")
        },
        joinStr = DataSqlJoin.OR
)
```

使用建议：

- 适合放在自定义 `Mapper` 查询方法上
- `field` 必须确保在 `LoginUser` 中真实存在
- `colunm` 必须写数据库真实列名
- 如果是复杂联表查询，建议显式写表别名列名，例如 `u.dept_id`

补充说明：

- 当前仓库里已经具备完整的数据权限基础设施
- 但业务 Mapper 中暂时还没有现成的 `@DataPermission` 示例，新增业务时可以直接按上面的方式接入

## light-generator 自动生成代码

`light-generator` 用于根据数据库表结构，自动生成标准化的 `Entity`、`Mapper`、`Service`、`ServiceImpl`、`Controller`、`DTO`、`VO`、`Query` 和 `Mapper XML`。

### 生成前准备

先修改两个配置文件：

1. `light-generator/src/main/resources/jdbc.properties`
2. `light-generator/src/main/resources/package.properties`

`jdbc.properties` 用来配置数据库连接：

```properties
JDBC_URL=jdbc:mysql://localhost:3307/elderly-care?useUnicode=true&useSSL=false&characterEncoding=utf8&allowPublicKeyRetrieval=true
JDBC_USER_NAME=root
JDBC_PASSWORD=123456
```

`package.properties` 用来配置生成代码的包名和输出目录：

```properties
PACKAGE_NAME=com.ash.system
MAPPER_PATH=light-system\\src\\main\\resources\\mapper\\
JAVA_OUT_PATH=light-system\\src\\main\\java
```

当前默认配置的含义是：

- 生成到 `light-system` 模块
- Java 代码输出到 `light-system/src/main/java`
- Mapper XML 输出到 `light-system/src/main/resources/mapper`
- Java 包名前缀为 `com.ash.system`

### 如何执行生成

直接运行 `light-generator` 模块中的 `com.ash.generator.Generator` 的 `main` 方法。

运行后会在控制台依次要求输入：

1. 表名，多个表用英文逗号分隔
2. 需要去掉的表前缀

示例：

```text
请输入表名，多个英文逗号分割：sys_user,sys_role
请输入需要去掉的前缀：sys_
```

### 会生成哪些文件

以 `sys_user` 为例，去掉前缀后会生成 `User` 这一组代码：

- `entity/User.java`
- `mapper/UserMapper.java`
- `resources/mapper/UserMapper.xml`
- `service/UserService.java`
- `service/impl/UserServiceImpl.java`
- `controller/UserController.java`
- `pojo/dto/UserDTO.java`
- `pojo/vo/UserVO.java`
- `pojo/query/UserQuery.java`

### 生成代码的默认约定

生成器已经和本项目基座做了对齐，生成后的代码默认具备这些特征：

- `Entity` 继承 `BaseEntity`
- `Service` 继承 `BaseService`
- `ServiceImpl` 继承 `BaseServiceImpl`
- `DTO` 继承 `BaseDTO`，字段默认带 `@EntityField`
- `VO` 继承 `BaseVO`
- `Query` 继承 `PageQuery`，字段默认带 `@Query`
- `Query` 会额外生成 `beginDate`、`endDate` 两个范围查询字段
- `Controller` 只生成基础控制器骨架，需要自行补接口

这意味着生成出来的代码可以直接接入本项目的统一 CRUD 体系，而不是单纯的 MyBatis-Plus 原始模板。

### 生成后的典型工作

自动生成完成后，通常还需要补这些内容：

- 在 `Controller` 中补充新增、修改、删除、详情、分页等接口
- 在 `DTO` 上补充参数校验注解
- 在 `ServiceImpl` 中实现前后置钩子逻辑
- 在 `VO` 组装额外的关联字段
- 根据需要在 `Mapper` 自定义方法上增加 `@DataPermission`

### 生成器模板位置

如需调整生成规则，可直接修改 `light-generator/src/main/resources/templates` 下的模板：

- `entity.java.ftl`
- `service.java.ftl`
- `serviceImpl.java.ftl`
- `mapper.java.ftl`
- `mapper.xml.ftl`
- `controller.java.ftl`
- `dto.java.ftl`
- `vo.java.ftl`
- `query.java.ftl`

另外，`EnhanceFreemarkerTemplateEngine` 已经把自定义文件输出目录分成了：

- `pojo/dto`
- `pojo/vo`
- `pojo/query`

## 开发建议

如果要在这个脚手架里新增一个完整业务模块，推荐顺序是：

1. 先建表或确认表结构
2. 使用 `light-generator` 生成基础代码
3. 根据业务需求补 DTO 校验、Service 钩子、VO 扩展字段
4. 需要权限隔离时，在 Mapper 方法上增加 `@DataPermission`
5. 最后补 Controller 接口和联调

这样可以最大化复用当前项目已经封装好的基础能力，减少重复写 CRUD 和查询拼装代码。
