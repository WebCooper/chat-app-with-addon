package com.company.humanchat.screen.chat;

import com.company.chat.entity.Conversation;
import com.company.chat.entity.Message;
import com.company.chat.service.MessagingService;
import com.company.humanchat.entity.User;
import io.jmix.core.DataManager;
import io.jmix.core.security.CurrentAuthentication;
import io.jmix.ui.Notifications;
import io.jmix.ui.component.Button;
import io.jmix.ui.component.TextArea;
import io.jmix.ui.screen.Screen;
import io.jmix.ui.screen.Subscribe;
import io.jmix.ui.screen.UiController;
import io.jmix.ui.screen.UiDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List; // Add this import
import java.util.UUID;
import java.util.stream.Collectors; // Add this import

@UiController("ChatScreen")
@UiDescriptor("chat-screen.xml")
public class ChatScreen extends Screen {
    @Autowired
    private MessagingService messagingService;

    @Autowired
    private CurrentAuthentication currentAuthentication;

    @Autowired
    private DataManager dataManager;

    @Autowired
    private Notifications notifications;

    @Autowired
    private io.jmix.ui.component.TextField<Object> subjectField;

    @Autowired
    private TextArea<Object> messageField;

    @Subscribe("createConversationBtn")
    public void onCreateConversationBtnClick1(final io.jmix.ui.component.Button.ClickEvent event) {
        String subject = subjectField.getValue().toString();
        String messageText = messageField.getValue().toString();

        if (subject == null || subject.trim().isEmpty()) {
            notifications.create()
                    .withCaption("Error")
                    .withDescription("Please enter a subject")
                    .withType(Notifications.NotificationType.WARNING)
                    .show();
            return;
        }

        if (messageText == null || messageText.trim().isEmpty()) {
            notifications.create()
                    .withCaption("Error")
                    .withDescription("Please enter a message")
                    .withType(Notifications.NotificationType.WARNING)
                    .show();
            return;
        }

        try {
            // Get current user
            User currentUser = (User) currentAuthentication.getUser();

            // Get all users for demonstration (in real app, you'd have a user selection mechanism)
            List<User> allUsers = dataManager.load(User.class).all().list(); // Fixed: Use generic type

            // Create conversation with all users as participants
            List<UUID> participantIds = allUsers.stream() // Fixed: Now stream() method is available
                    .map(User::getId)
                    .collect(Collectors.toList()); // Fixed: Use proper import

            Conversation conversation = messagingService.createConversation(subject, participantIds);

            // Send the first message
            Message message = messagingService.sendMessage(
                    conversation.getId(),
                    currentUser.getId(),
                    messageText
            );

            notifications.create()
                    .withCaption("Success")
                    .withDescription("Conversation created and message sent!")
                    .withType(Notifications.NotificationType.HUMANIZED)
                    .show();

            // Clear fields
            subjectField.setValue("");
            messageField.setValue("");

        } catch (Exception e) {
            notifications.create()
                    .withCaption("Error")
                    .withDescription("Failed to create conversation: " + e.getMessage())
                    .withType(Notifications.NotificationType.ERROR)
                    .show();
        }
    }

    @Subscribe("testMessagingBtn")
    public void onTestMessagingBtnClick(final Button.ClickEvent event) {
        try {
            // Get current user
            User currentUser = (User) currentAuthentication.getUser();

            // Get user's conversations
            List<Conversation> conversations = messagingService.getUserConversations(currentUser.getId()); // Fixed: Use generic type

            StringBuilder info = new StringBuilder();
            info.append("User: ").append(currentUser.getDisplayName()).append("\n");
            info.append("Total conversations: ").append(conversations.size()).append("\n\n");

            for (Conversation conv : conversations) { // Fixed: Now works with proper generic type
                info.append("Conversation: ").append(conv.getSubject() != null ? conv.getSubject() : "No subject").append("\n");

                // Get messages in this conversation
                List<Message> messages = messagingService.getConversationMessages(conv.getId()); // Fixed: Use generic type
                info.append("Messages: ").append(messages.size()).append("\n");

                // Get unread count
                Integer unreadCount = messagingService.getUnreadCount(conv.getId(), currentUser.getId());
                info.append("Unread: ").append(unreadCount).append("\n\n");
            }

            notifications.create()
                    .withCaption("Messaging Add-on Test")
                    .withDescription(info.toString())
                    .withType(Notifications.NotificationType.TRAY)
                    .show();

        } catch (Exception e) {
            notifications.create()
                    .withCaption("Error")
                    .withDescription("Failed to test messaging: " + e.getMessage())
                    .withType(Notifications.NotificationType.ERROR)
                    .show();
        }
    }
}