package udpm.hn.server.infrastructure.constant;

public final class MappingConstants {

  /* API BASE ROLE */
  public static final String ADMIN = "/admin";

  public static final String STAFF = "/staff";

  public static final String CUSTOMER = "/customer";

  /* API VERSION PREFIX */
  public static final String API_VERSION_PREFIX = "/api/v1";
  public static final String API_ADDRESS_PREFIX = API_VERSION_PREFIX + "/address";
  public static final String API_CLOUD_PREFIX = API_VERSION_PREFIX + "/cloud";
  public static final String API_SHIPPING = API_VERSION_PREFIX + "/shipping";
  public static final String API_VNPAY = API_VERSION_PREFIX + "/vnpay";
  /* AUTHENTICATION */
  public static final String API_AUTH_PREFIX = API_VERSION_PREFIX + "/auth";

  /* API COMMON */
  public static final String API_COMMON = API_VERSION_PREFIX + "/common";

  /* API FOR ROLE ADMIN */
  public static final String API_ADMIN_PREFIX = API_VERSION_PREFIX + ADMIN;

  public static final String API_ADMIN_KHACH_HANG = API_ADMIN_PREFIX + "/khach-hang";
  public static final String API_ADMIN_CA_LAM = API_ADMIN_PREFIX + "/ca-lam";
  public static final String API_ADMIN_LICH_LAM = API_ADMIN_PREFIX + "/lich-lam";
  public static final String API_ADMIN_GIAO_CA = API_ADMIN_PREFIX + "/giao-ca";
  public static final String API_ADMIN_NHAN_VIEN = API_ADMIN_PREFIX + "/nhan-vien";
  public static final String API_ADMIN_HOA_DON = API_ADMIN_PREFIX + "/hoa-don";
  public static final String API_ADMIN_XUAT_XU = API_ADMIN_PREFIX + "/xuat-xu";
  public static final String API_ADMIN_THUONG_HIEU = API_ADMIN_PREFIX + "/thuong-hieu";
  public static final String API_ADMIN_MAU_SAC = API_ADMIN_PREFIX + "/mau-sac";
  public static final String API_ADMIN_CO_AO = API_ADMIN_PREFIX + "/co-ao";
  public static final String API_ADMIN_TAY_AO = API_ADMIN_PREFIX + "/tay-ao";
  public static final String API_ADMIN_CHAT_LIEU = API_ADMIN_PREFIX + "/chat-lieu";
  public static final String API_ADMIN_HOA_TIET = API_ADMIN_PREFIX + "/hoa-tiet";
  public static final String API_ADMIN_KHOA = API_ADMIN_PREFIX + "/khoa";
  public static final String API_ADMIN_KICH_CO = API_ADMIN_PREFIX + "/kich-co";
  public static final String API_ADMIN_SAN_PHAM = API_ADMIN_PREFIX + "/san-pham";
  public static final String API_ADMIN_BAN_HANG = API_ADMIN_PREFIX + "/ban-hang";
  public static final String API_ADMIN_DANH_GIA = API_ADMIN_PREFIX + "/danh-gia";
  public static final String API_ADMIN_THONG_BAO = API_ADMIN_PREFIX + "/thong-bao";
  public static final String API_ADMIN_KIEU_DANG = API_ADMIN_PREFIX + "/kieu-dang";
  ;
  /* API FOR ROLE STAFF */
  public static final String API_STAFF_PREFIX = API_VERSION_PREFIX + STAFF;

  /* API FOR ROLE CUSTOMER */
  public static final String API_CUSTOMER_PREFIX = API_VERSION_PREFIX + CUSTOMER;
  public static final String API_CUSTOMER_TRANG_CHU = API_CUSTOMER_PREFIX + "/trang-chu";

  /* API PUBLIC */
  public static final String API_PUBLIC_PREFIX = API_VERSION_PREFIX + "/public";
}
