const { onDocumentCreated } = require("firebase-functions/v2/firestore");

const admin = require("firebase-admin");

admin.initializeApp();

exports.sendPushNotification = onDocumentCreated(
    "user_notifications/{notificationId}",

    async (event) => {

        const notification = event.data.data();

        const userId = notification.userId;

        const userDoc =
            await admin.firestore()
                .collection("users")
                .doc(userId)
                .get();

        const fcmToken =
            userDoc.data().fcmToken;

        if (!fcmToken) {
            return null;
        }

        const payload = {

            notification: {

                title: notification.title,

                body: notification.message
            }
        };

        return admin.messaging()
            .send({
                token: fcmToken,

                notification: {

                    title: notification.title,

                    body: notification.message
                }
            });
    }
);