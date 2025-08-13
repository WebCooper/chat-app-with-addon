package com.company.humanchat.screen.chattest;

import com.company.chat.entity.Conversation;
import com.company.chat.entity.Message;
import com.company.chat.service.MessagingService;
import io.jmix.ui.Notifications;
import io.jmix.ui.component.Button;
import io.jmix.ui.component.TextArea;
import io.jmix.ui.component.TextField;
import io.jmix.ui.model.CollectionContainer;
import io.jmix.ui.screen.Screen;
import io.jmix.ui.screen.Subscribe;
import io.jmix.ui.screen.UiController;
import io.jmix.ui.screen.UiDescriptor;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@UiController("ChatTest")
@UiDescriptor("chat-test.xml")
public class ChatTest extends Screen {
    @Autowired
    private MessagingService messagingService;

    @Autowired
    private TextField<String> subjectField;
    @Autowired
    private TextField<String> participantIdsField;
    @Autowired
    private TextField<String> conversationIdField;
    @Autowired
    private TextField<String> senderIdField;
    @Autowired
    private TextArea<String> messageTextField;
    @Autowired
    private TextField<String> userIdField;
    @Autowired
    private TextField<String> lastReadMessageIdField;

    @Autowired
    private CollectionContainer<Conversation> conversationsDc;
    @Autowired
    private CollectionContainer<Message> messagesDc;

    @Autowired
    private Notifications notifications;

    @Subscribe("createConversationBtn")
    public void onCreateConversationBtnClick(Button.ClickEvent event) {
        try {
            List<UUID> participantIds = Arrays.stream(participantIdsField.getValue().split(","))
                    .map(String::trim)
                    .map(UUID::fromString)
                    .collect(Collectors.toList());

            Conversation conv = messagingService.createConversation(subjectField.getValue(), participantIds);
            notifications.create().withCaption("Created conversation: " + conv.getId()).show();
        } catch (Exception e) {
            notifications.create().withCaption("Error: " + e.getMessage()).show();
        }
    }

    @Subscribe("sendMessageBtn")
    public void onSendMessageBtnClick(Button.ClickEvent event) {
        try {
            UUID convId = UUID.fromString(conversationIdField.getValue());
            UUID senderId = UUID.fromString(senderIdField.getValue());
            Message msg = messagingService.sendMessage(convId, senderId, messageTextField.getValue());
            notifications.create().withCaption("Message sent: " + msg.getId()).show();
        } catch (Exception e) {
            notifications.create().withCaption("Error: " + e.getMessage()).show();
        }
    }

    @Subscribe("loadUserConversationsBtn")
    public void onLoadUserConversationsBtnClick(Button.ClickEvent event) {
        UUID userId = UUID.fromString(userIdField.getValue());
        conversationsDc.setItems(messagingService.getUserConversations(userId));
    }

    @Subscribe("loadMessagesBtn")
    public void onLoadMessagesBtnClick(Button.ClickEvent event) {
        UUID convId = UUID.fromString(conversationIdField.getValue());
        messagesDc.setItems(messagingService.getConversationMessages(convId));
    }

    @Subscribe("markAsReadBtn")
    public void onMarkAsReadBtnClick(Button.ClickEvent event) {
        UUID convId = UUID.fromString(conversationIdField.getValue());
        UUID userId = UUID.fromString(userIdField.getValue());
        UUID lastReadId = UUID.fromString(lastReadMessageIdField.getValue());
        messagingService.markAsRead(convId, userId, lastReadId);
        notifications.create().withCaption("Marked as read").show();
    }

    @Subscribe("getUnreadCountBtn")
    public void onGetUnreadCountBtnClick(Button.ClickEvent event) {
        UUID convId = UUID.fromString(conversationIdField.getValue());
        UUID userId = UUID.fromString(userIdField.getValue());
        Integer count = messagingService.getUnreadCount(convId, userId);
        notifications.create().withCaption("Unread count: " + count).show();
    }
}