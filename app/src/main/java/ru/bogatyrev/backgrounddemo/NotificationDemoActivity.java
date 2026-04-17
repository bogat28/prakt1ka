package ru.bogatyrev.backgrounddemo;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class NotificationDemoActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "demo_channel";
    private static final String CHANNEL_NAME = "Демонстрационный канал";
    private static final int NOTIFICATION_ID = 1001;
    private static final int PERIODIC_NOTIFICATION_ID = 1002;
    private static final int ALARM_REQUEST_CODE = 100;

    private NotificationManager mNotificationManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_demo);
        showSimpleNotification();

        mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannel();

        initButtons();
    }
    private static final int REQUEST_POST_NOTIFICATIONS = 100;

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{android.Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_POST_NOTIFICATIONS);
            }
        }
    }
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Канал для демонстрации уведомлений");
            mNotificationManager.createNotificationChannel(channel);
        }
    }

    private void initButtons() {
        Button simpleBtn = findViewById(R.id.simple_notification_button);
        Button actionBtn = findViewById(R.id.action_notification_button);
        Button progressBtn = findViewById(R.id.progress_notification_button);
        Button bigTextBtn = findViewById(R.id.big_text_notification_button);
        Button bigPictureBtn = findViewById(R.id.big_picture_notification_button);
        Button cancelBtn = findViewById(R.id.cancel_notification_button);
        Button periodicBtn = findViewById(R.id.periodic_notification_button); // новая кнопка

        simpleBtn.setOnClickListener(v -> showSimpleNotification());
        actionBtn.setOnClickListener(v -> showActionNotification());
        progressBtn.setOnClickListener(v -> showProgressNotification());
        bigTextBtn.setOnClickListener(v -> showBigTextNotification());
        bigPictureBtn.setOnClickListener(v -> showBigPictureNotification());   // САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 1
        cancelBtn.setOnClickListener(v -> mNotificationManager.cancel(NOTIFICATION_ID));
        periodicBtn.setOnClickListener(v -> schedulePeriodicNotification());   // САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 2

        // САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 3: группировка – можно отдельной кнопкой
        Button groupBtn = findViewById(R.id.group_notification_button);
        if (groupBtn != null) {
            groupBtn.setOnClickListener(v -> showGroupedNotifications());
        }
    }

    private PendingIntent getPendingIntent(String actionExtra) {
        Intent intent = new Intent(this, NotificationDemoActivity.class);
        intent.putExtra("action", actionExtra);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        return PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private void showSimpleNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Простое уведомление")
                .setContentText("Это пример простого уведомления")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(getPendingIntent("simple"))
                .setAutoCancel(true);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
    }

    private void showActionNotification() {
        PendingIntent okPendingIntent = getPendingIntent("OK");
        PendingIntent cancelPendingIntent = getPendingIntent("CANCEL");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с действиями")
                .setContentText("Выберите действие")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .addAction(android.R.drawable.ic_menu_more, "OK", okPendingIntent)
                .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Отмена", cancelPendingIntent)
                .setAutoCancel(true);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressNotification() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка файла")
                .setContentText("Идёт загрузка...")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, 0, false);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());

        new Handler().postDelayed(() -> updateProgress(30), 1000);
        new Handler().postDelayed(() -> updateProgress(60), 2000);
        new Handler().postDelayed(() -> {
            updateProgress(100);
            showProgressComplete();
        }, 3000);
    }

    private void updateProgress(int progress) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка файла")
                .setContentText("Загружено " + progress + "%")
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setProgress(100, progress, false);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
    }

    private void showProgressComplete() {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Загрузка завершена")
                .setContentText("Файл успешно загружен")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setProgress(0, 0, false)
                .setAutoCancel(true);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
    }

    private void showBigTextNotification() {
        String longText = "Это очень длинный текст уведомления. " +
                "Обычное уведомление показывает только первую строку, " +
                "но если использовать BigTextStyle, можно показать весь текст. " +
                "Пользователь может развернуть уведомление, чтобы увидеть полное содержимое. " +
                "Это полезно для отображения подробных сообщений, логов или ошибок.";

        NotificationCompat.BigTextStyle bigTextStyle = new NotificationCompat.BigTextStyle()
                .bigText(longText)
                .setBigContentTitle("Большое уведомление")
                .setSummaryText("Дополнительная информация");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с большим текстом")
                .setContentText(longText.substring(0, 50) + "...")
                .setStyle(bigTextStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, builder.build());
    }

    // ========== САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 1: Уведомление с изображением (BigPictureStyle) ==========
    private void showBigPictureNotification() {
        Bitmap largeIcon = BitmapFactory.decodeResource(getResources(), android.R.drawable.ic_menu_gallery);
        NotificationCompat.BigPictureStyle bigPictureStyle = new NotificationCompat.BigPictureStyle()
                .bigPicture(largeIcon)
                .setBigContentTitle("Изображение обложки")
                .setSummaryText("Книга: Война и мир");

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Уведомление с изображением")
                .setContentText("Нажмите, чтобы развернуть")
                .setStyle(bigPictureStyle)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true);
        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID + 1, builder.build());
    }

    // ========== САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 2: Периодические уведомления через AlarmManager ==========
    private void schedulePeriodicNotification() {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, NotificationReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, ALARM_REQUEST_CODE,
                intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        long interval = AlarmManager.INTERVAL_HOUR; // каждый час (можно уменьшить для теста)
        long triggerTime = System.currentTimeMillis() + interval;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerTime, pendingIntent);
        } else {
            alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, triggerTime, interval, pendingIntent);
        }
    }

    // ========== САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 3: Группировка уведомлений ==========
    private void showGroupedNotifications() {
        NotificationCompat.Builder builder1 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Сообщение 1")
                .setContentText("Первое сообщение в группе")
                .setGroup("my_group")
                .setGroupSummary(false)
                .setAutoCancel(true);
        NotificationCompat.Builder builder2 = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Сообщение 2")
                .setContentText("Второе сообщение в группе")
                .setGroup("my_group")
                .setGroupSummary(false)
                .setAutoCancel(true);
        NotificationCompat.Builder summaryBuilder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Группа уведомлений")
                .setContentText("2 новых сообщения")
                .setGroup("my_group")
                .setGroupSummary(true)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this).notify(3001, builder1.build());
        NotificationManagerCompat.from(this).notify(3002, builder2.build());
        NotificationManagerCompat.from(this).notify(3000, summaryBuilder.build());
    }
}