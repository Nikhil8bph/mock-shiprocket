package com.woodmistri.shiprocketmock.mapper;

import com.woodmistri.shiprocketmock.dtos.common.*;
import com.woodmistri.shiprocketmock.entities.*;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface PersistenceMapper {

    ApiUserDto toDto(ApiUserEntity entity);

    ApiUserEntity toEntity(ApiUserDto dto);

    AuthTokenDto toDto(AuthTokenEntity entity);

    AuthTokenEntity toEntity(AuthTokenDto dto);

    @Mapping(target = "orderId", source = "order.id")
    ShipmentDto toDto(ShipmentEntity entity);

    @Mapping(target = "order", ignore = true)
    ShipmentEntity toEntity(ShipmentDto dto);

    List<ShipmentDto> toShipmentDtos(List<ShipmentEntity> entities);

    OrderItemDto toDto(OrderItemEntity entity);

    @Mapping(target = "order", ignore = true)
    OrderItemEntity toEntity(OrderItemDto dto);

    List<OrderItemDto> toOrderItemDtos(List<OrderItemEntity> entities);

    OrderDto toDto(OrderEntity entity);

    @Mapping(target = "items", ignore = true)
    @Mapping(target = "shipments", ignore = true)
    OrderEntity toEntity(OrderDto dto);

    List<OrderDto> toOrderDtos(List<OrderEntity> entities);

    CourierDto toDto(CourierEntity entity);

    CourierEntity toEntity(CourierDto dto);

    List<CourierDto> toCourierDtos(List<CourierEntity> entities);

    BlockedPincodeDto toDto(BlockedPincodeEntity entity);

    BlockedPincodeEntity toEntity(BlockedPincodeDto dto);

    List<BlockedPincodeDto> toBlockedPincodeDtos(List<BlockedPincodeEntity> entities);

    PickupLocationDto toDto(PickupLocationEntity entity);

    PickupLocationEntity toEntity(PickupLocationDto dto);

    List<PickupLocationDto> toPickupLocationDtos(List<PickupLocationEntity> entities);

    ChannelDto toDto(ChannelEntity entity);

    ChannelEntity toEntity(ChannelDto dto);

    List<ChannelDto> toChannelDtos(List<ChannelEntity> entities);

    TrackingActivityDto toDto(TrackingActivityEntity entity);

    TrackingActivityEntity toEntity(TrackingActivityDto dto);

    List<TrackingActivityDto> toTrackingActivityDtos(List<TrackingActivityEntity> entities);

    @Mapping(target = "ndrCaseId", source = "ndrCase.id")
    NdrHistoryDto toDto(NdrHistoryEntity entity);

    @Mapping(target = "ndrCase", ignore = true)
    NdrHistoryEntity toEntity(NdrHistoryDto dto);

    List<NdrHistoryDto> toNdrHistoryDtos(List<NdrHistoryEntity> entities);

    NdrCaseDto toDto(NdrCaseEntity entity);

    @Mapping(target = "history", ignore = true)
    NdrCaseEntity toEntity(NdrCaseDto dto);

    List<NdrCaseDto> toNdrCaseDtos(List<NdrCaseEntity> entities);

    ProductDto toDto(ProductEntity entity);

    ProductEntity toEntity(ProductDto dto);

    List<ProductDto> toProductDtos(List<ProductEntity> entities);

    ListingDto toDto(ListingEntity entity);

    ListingEntity toEntity(ListingDto dto);

    List<ListingDto> toListingDtos(List<ListingEntity> entities);

    WalletAccountDto toDto(WalletAccountEntity entity);

    WalletAccountEntity toEntity(WalletAccountDto dto);

    WalletStatementDto toDto(WalletStatementEntity entity);

    WalletStatementEntity toEntity(WalletStatementDto dto);

    List<WalletStatementDto> toWalletStatementDtos(List<WalletStatementEntity> entities);

    DiscrepancyDto toDto(DiscrepancyEntity entity);

    DiscrepancyEntity toEntity(DiscrepancyDto dto);

    List<DiscrepancyDto> toDiscrepancyDtos(List<DiscrepancyEntity> entities);

    FileImportDto toDto(FileImportEntity entity);

    FileImportEntity toEntity(FileImportDto dto);

    CountryDto toDto(CountryEntity entity);

    List<CountryDto> toCountryDtos(List<CountryEntity> entities);

    CountryZoneDto toDto(CountryZoneEntity entity);

    List<CountryZoneDto> toCountryZoneDtos(List<CountryZoneEntity> entities);

    PostcodeLocalityDto toDto(PostcodeLocalityEntity entity);

    InternationalKycDto toDto(InternationalKycEntity entity);

    InternationalKycEntity toEntity(InternationalKycDto dto);

    BankDetailDto toDto(BankDetailEntity entity);

    BankDetailEntity toEntity(BankDetailDto dto);

    EmailNotificationDto toDto(EmailNotificationEntity entity);

    EmailNotificationEntity toEntity(EmailNotificationDto dto);

    List<EmailNotificationDto> toEmailNotificationDtos(List<EmailNotificationEntity> entities);
}
