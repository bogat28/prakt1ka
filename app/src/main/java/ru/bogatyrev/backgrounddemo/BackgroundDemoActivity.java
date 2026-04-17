package ru.bogatyrev.backgrounddemo;

import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class BackgroundDemoActivity extends AppCompatActivity {

    // Таймер (Handler)
    private TextView mTimerText;
    private Button mStartTimerButton;
    private Button mStopTimerButton;
    private Handler mHandler = new Handler();
    private int mSeconds = 0;
    private boolean mTimerRunning = false;
    private Runnable mTimerRunnable;

    // Фоновая загрузка (AsyncTask)
    private ProgressBar mProgressBar;
    private TextView mProgressText;
    private TextView mResultText;
    private Button mStartLoadingButton;
    private Button mCancelLoadingButton;   // САМОСТОЯТЕЛЬНОЕ ЗАДАНИЕ 1 – кнопка отмены
    private LoadingTask mLoadingTask;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_background_demo);

        initTimer();
        initLoading();
    }

    // ==================== ТАЙМЕР (HANDLER) ====================
    private void initTimer() {
        mTimerText = findViewById(R.id.timer_text);
        mStartTimerButton = findViewById(R.id.start_timer_button);
        mStopTimerButton = findViewById(R.id.stop_timer_button);

        mStartTimerButton.setOnClickListener(v -> startTimer());
        mStopTimerButton.setOnClickListener(v -> stopTimer());
    }

    private void startTimer() {
        mTimerRunning = true;
        mSeconds = 0;
        mStartTimerButton.setEnabled(false);
        mStopTimerButton.setEnabled(true);
        mTimerText.setText("0 секунд");
        runTimer();
    }

    private void runTimer() {
        mTimerRunnable = new Runnable() {
            @Override
            public void run() {
                if (mTimerRunning) {
                    mSeconds++;
                    mTimerText.setText(mSeconds + " секунд");
                    mHandler.postDelayed(this, 1000);
                }
            }
        };
        mHandler.post(mTimerRunnable);
    }

    private void stopTimer() {
        mTimerRunning = false;
        mStartTimerButton.setEnabled(true);
        mStopTimerButton.setEnabled(false);
        mHandler.removeCallbacks(mTimerRunnable);
    }

    // ==================== ФОНОВАЯ ЗАГРУЗКА (ASYNCTASK) ====================
    private void initLoading() {
        mProgressBar = findViewById(R.id.progress_bar);
        mProgressText = findViewById(R.id.progress_text);
        mResultText = findViewById(R.id.result_text);
        mStartLoadingButton = findViewById(R.id.start_loading_button);
        mCancelLoadingButton = findViewById(R.id.cancel_loading_button);

        mStartLoadingButton.setOnClickListener(v -> startLoading());
        mCancelLoadingButton.setOnClickListener(v -> cancelLoading());
    }

    private void startLoading() {
        mStartLoadingButton.setEnabled(false);
        mCancelLoadingButton.setEnabled(true);
        mResultText.setText("");
        mProgressBar.setProgress(0);
        mProgressText.setText("Прогресс: 0%");
        mLoadingTask = new LoadingTask();
        mLoadingTask.execute(100);
    }


    private void cancelLoading() {
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }

    private class LoadingTask extends android.os.AsyncTask<Integer, Integer, String> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            mResultText.setText("Начинаем загрузку...");
        }

        @Override
        protected String doInBackground(Integer... params) {
            int max = params[0];
            try {
                for (int i = 1; i <= max; i++) {

                    if (isCancelled()) {
                        return "Загрузка отменена";
                    }
                    Thread.sleep(100);


                    if (i == 50 && !isCancelled()) {
                        throw new Exception("Ошибка сети: потеря соединения");
                    }
                    publishProgress(i, max);
                }
                return "Загрузка завершена! Загружено " + max + " элементов";
            } catch (InterruptedException e) {
                return "Загрузка прервана";
            } catch (Exception e) {

                return "Ошибка: " + e.getMessage();
            }
        }

        @Override
        protected void onProgressUpdate(Integer... values) {
            int current = values[0];
            int total = values[1];
            int percent = (current * 100) / total;
            mProgressBar.setProgress(percent);
            mProgressText.setText("Прогресс: " + percent + "% (" + current + "/" + total + ")");
        }

        @Override
        protected void onPostExecute(String result) {
            mResultText.setText(result);
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            if (result.startsWith("Ошибка")) {
                Toast.makeText(BackgroundDemoActivity.this, result, Toast.LENGTH_LONG).show();
            }
        }


        @Override
        protected void onCancelled(String result) {
            mResultText.setText(result != null ? result : "Загрузка отменена");
            mStartLoadingButton.setEnabled(true);
            mCancelLoadingButton.setEnabled(false);
            Toast.makeText(BackgroundDemoActivity.this, "Загрузка отменена", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        mTimerRunning = false;
        if (mLoadingTask != null) {
            mLoadingTask.cancel(true);
        }
    }
}