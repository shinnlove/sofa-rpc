/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.alipay.sofa.rpc.common;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 将待执行工作放入队列，按批交给执行器处理。 实现入口见{@link #run}、{@link #scheduleFlush}。
 *
 * 批量执行队列
 *
 * @author chengming
 * @version BatchExecutorQueue.java, v 0.1 2024年02月28日 5:36 PM chengming
 */
public class BatchExecutorQueue<T> {

    static final int            DEFAULT_QUEUE_SIZE = 128;

    private final Queue<T>      queue;

    private final AtomicBoolean scheduled;

    private final int           chunkSize;

    /**
     * 使用{@code DEFAULT_QUEUE_SIZE} 调用本类的另一构造入口，沿用相同的初始化流程。
     */
    public BatchExecutorQueue() {
        this(DEFAULT_QUEUE_SIZE);
    }

    /**
     * 构造时以 {@code new ConcurrentLinkedQueue<>()} 初始化 {@code queue}。
     *
     * @param chunkSize 整型值
     */
    public BatchExecutorQueue(int chunkSize) {
        this.queue = new ConcurrentLinkedQueue<>();
        this.scheduled = new AtomicBoolean(false);
        this.chunkSize = chunkSize;
    }

    /**
     * 将处理交给{@link #scheduleFlush}。
     *
     * @param message {@code T} 类型的 {@code message}
     * @param executor 执行本步骤任务的线程执行器
     */
    public void enqueue(T message, Executor executor) {
        queue.add(message);
        scheduleFlush(executor);
    }

    /**
     * 将处理交给{@link #run}。
     *
     * @param executor 执行本步骤任务的线程执行器
     */
    protected void scheduleFlush(Executor executor) {
        if (scheduled.compareAndSet(false, true)) {
            executor.execute(() -> this.run(executor));
        }
    }

    /**
     * 相关处理见{@link #flush}、{@link #prepare}。
     *
     * @param executor 执行本步骤任务的线程执行器
     */
    void run(Executor executor) {
        try {
            Queue<T> snapshot = new LinkedList<>();
            T item;
            while ((item = queue.poll()) != null) {
                snapshot.add(item);
            }
            int i = 0;
            boolean flushedOnce = false;
            while ((item = snapshot.poll()) != null) {
                if (snapshot.size() == 0) {
                    flushedOnce = false;
                    break;
                }
                if (i == chunkSize) {
                    i = 0;
                    flush(item);
                    flushedOnce = true;
                } else {
                    prepare(item);
                    i++;
                }
            }
            if ((i != 0 || !flushedOnce) && item != null) {
                flush(item);
            }
        } finally {
            scheduled.set(false);
            if (!queue.isEmpty()) {
                scheduleFlush(executor);
            }
        }
    }

    protected void prepare(T item) {
    }

    /**
     * 把仍在缓冲区或写队列中的内容交给下游输出。
     *
     * @param item {@code T} 类型的 {@code item}
     */
    protected void flush(T item) {
    }

    /**
     * UT only
     * @return
     */
    @Deprecated
    public AtomicBoolean getScheduled() {
        return scheduled;
    }

    /**
     * UT only
     * @return
     */
    @Deprecated
    public Queue<T> getQueue() {
        return queue;
    }
}