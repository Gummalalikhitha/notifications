package com.app.Notifications.grpc;
//import com.app.Notifications.dto.OtpVerifyRequest;
import com.app.Notifications.entity.Category;
import com.app.Notifications.entity.NotificationType;
import com.app.Notifications.repository.CategoryRepository;
import com.app.Notifications.repository.NotificationtypeRepository;
import com.app.Notifications.service.NotificationService;
import com.app.Notifications.service.OtpSenderService;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
@RequiredArgsConstructor
public class GrpcNotificationService extends NotificationServiceGrpc.NotificationServiceImplBase {

    private final NotificationService notificationService;
    private final CategoryRepository categoryRepository;
    private final NotificationtypeRepository notificationTypeRepository;
    private final OtpSenderService otpService;

    @Override
    public void sendNotification(
            SendNotificationRequest request,
            StreamObserver<NotificationResponse> responseObserver) {

        try {
            // Convert gRPC → DTO
            com.app.Notifications.dto.SendNotificationRequest dto =
                    new com.app.Notifications.dto.SendNotificationRequest();

            dto.setSenderId(request.getSenderId());
            dto.setReceiverId(request.getReceiverId());
            dto.setTitle(request.getTitle());
            dto.setMessage(request.getMessage());
            dto.setLink(request.getLink());

            Category category = categoryRepository.findByName(request.getCategory())
                    .orElseThrow(() -> new RuntimeException("Category not found"));

            NotificationType type = notificationTypeRepository.findByName(request.getNotificationType())
                    .orElseThrow(() -> new RuntimeException("NotificationType not found"));

            dto.setCategory(category.getName());
            dto.setNotificationType(type.getName());

            var saved = notificationService.sendNotification(dto);

            // Convert DTO → gRPC
            NotificationResponse response = NotificationResponse.newBuilder()
                    .setId(saved.getId())
                    .setSenderId(saved.getSenderId())
                    .setReceiverId(saved.getReceiverId())
                    .setTitle(saved.getTitle())
                    .setCategory(saved.getCategory())
                    .setNotificationType(saved.getNotificationType())
                    .setNotificationStatusValue(saved.getNotificationStatus().ordinal())
                    .setMessage(saved.getMessage() != null ? saved.getMessage() : "")
                    .setLink(saved.getLink() != null ? saved.getLink() : "")
                    .setIsRead(saved.isRead())
                    .setIsStarred(saved.isStarred())
                    .setIsDeleted(saved.isDeleted())
                    .setCreatedAt(saved.getCreatedAt().toString())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();

        } catch (Exception e) {
            responseObserver.onError(e);
        }
    }
    @Override
    public void send(OtpSendContext request,
                        StreamObserver<OtpSendResponse> responseObserver) {

        // ✅ Convert gRPC → DTO (use full path to avoid confusion)
        com.app.Notifications.dto.OtpSendContext dto =
                com.app.Notifications.dto.OtpSendContext.builder()
                        .email(request.getEmail())
                        .phoneNumber(request.getPhoneNumber())
//                        .otp(request.getOtp())
                        .otpPurpose(request.getOtpPurpose())
                        .channel(mapChannel(request.getChannel())) // ✅ NOW CORRECT
                        .build();

        otpService.sendOtp(dto);

        // ✅ Response
        OtpSendResponse response = OtpSendResponse.newBuilder()
                .setMessage("OTP sent successfully")
                .setSuccess(true)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    // ✅ gRPC enum → Entity enum
    private com.app.Notifications.entity.OtpChannel mapChannel(com.app.Notifications.grpc.OtpChannel grpcChannel) {
        switch (grpcChannel) {
            case EMAIL:
                return com.app.Notifications.entity.OtpChannel.EMAIL;
            case SMS:
                return com.app.Notifications.entity.OtpChannel.SMS;
            case WHATSAPP:
                return com.app.Notifications.entity.OtpChannel.WHATSAPP;
            default:
                throw new IllegalArgumentException("Unknown channel: " + grpcChannel);
        }
    }
    @Override
    public void verify(OtpVerifyRequest request,
                       StreamObserver<OtpSendResponse> responseObserver) {

        // ✅ Convert gRPC → DTO (use full path to avoid confusion)
        com.app.Notifications.dto.OtpVerifyRequest dto =
                com.app.Notifications.dto.OtpVerifyRequest.builder()
                        .identifier(request.getIdentifier())
                        .otp(request.getOtp())
                        .otpPurpose(request.getOtpPurpose())
                        .channel(mapChannel(request.getChannel())) // ✅ NOW CORRECT
                        .build();

        otpService.verify(dto);

        // ✅ Response
        OtpSendResponse response = OtpSendResponse.newBuilder()
                .setMessage("OTP sent successfully")
                .setSuccess(true)
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }


}