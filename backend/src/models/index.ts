// ============================
// Nhóm 1: Người dùng và phân quyền
// ============================
export { default as Role } from './Role';
export { default as User } from './User';
export { default as Customer } from './Customer';
export { default as Staff } from './Staff';

// ============================
// Nhóm 2: Thú cưng
// ============================
export { default as PetType } from './PetType';
export { default as PetBreed } from './PetBreed';
export { default as Pet } from './Pet';
export { default as PetMedicalRecord } from './PetMedicalRecord';
export { default as Vaccination } from './Vaccination';

// ============================
// Nhóm 3: Dịch vụ
// ============================
export { default as ServiceCategory } from './ServiceCategory';
export { default as Service } from './Service';
export { default as ServicePetType } from './ServicePetType';
export { default as ServicePrice } from './ServicePrice';

// ============================
// Nhóm 4: Lịch hẹn và sử dụng dịch vụ
// ============================
export { default as Appointment } from './Appointment';
export { default as AppointmentService } from './AppointmentService';

// ============================
// Nhóm 5: Khuyến mãi và sale
// ============================
export { default as Promotion } from './Promotion';
export { default as PromotionTarget } from './PromotionTarget';
export { default as CustomerPromotion } from './CustomerPromotion';

// ============================
// Nhóm 6: Đơn hàng và thanh toán
// ============================
export { default as Order } from './Order';
export { default as OrderItem } from './OrderItem';
export { default as Payment } from './Payment';

// ============================
// Nhóm 7: Sản phẩm và kho
// ============================
export { default as ProductCategory } from './ProductCategory';
export { default as Product } from './Product';
export { default as InventoryLog } from './InventoryLog';

// ============================
// Nhóm 8: Đánh giá và phản hồi
// ============================
export { default as Review } from './Review';

// Re-export interfaces
export type { IRole } from './Role';
export type { IUser } from './User';
export type { ICustomer } from './Customer';
export type { IStaff } from './Staff';
export type { IPetType } from './PetType';
export type { IPetBreed } from './PetBreed';
export type { IPet } from './Pet';
export type { IPetMedicalRecord } from './PetMedicalRecord';
export type { IVaccination } from './Vaccination';
export type { IServiceCategory } from './ServiceCategory';
export type { IService } from './Service';
export type { IServicePetType } from './ServicePetType';
export type { IServicePrice } from './ServicePrice';
export type { IAppointment } from './Appointment';
export type { IAppointmentService } from './AppointmentService';
export type { IPromotion } from './Promotion';
export type { IPromotionTarget } from './PromotionTarget';
export type { ICustomerPromotion } from './CustomerPromotion';
export type { IOrder } from './Order';
export type { IOrderItem } from './OrderItem';
export type { IPayment } from './Payment';
export type { IProductCategory } from './ProductCategory';
export type { IProduct } from './Product';
export type { IInventoryLog } from './InventoryLog';
export type { IReview } from './Review';
