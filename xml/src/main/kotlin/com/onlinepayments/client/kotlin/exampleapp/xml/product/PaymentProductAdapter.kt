/*
 * Do not remove or alter the notices in this preamble.
 *
 * This software is owned by Worldline and may not be be altered, copied, reproduced, republished, uploaded, posted, transmitted or distributed in any way, without the prior written consent of Worldline.
 *
 * Copyright © 2026 Worldline and/or its affiliates.
 *
 * All rights reserved. License grant and user rights and obligations according to the applicable license agreement.
 *
 * Please contact Worldline for questions regarding license and user rights.
 */

package com.onlinepayments.client.kotlin.exampleapp.xml.product

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.onlinepayments.client.kotlin.exampleapp.xml.databinding.ListitemPaymentProductBinding
import com.onlinepayments.sdk.client.android.domain.accountOnFile.AccountOnFile
import com.onlinepayments.sdk.client.android.domain.paymentProduct.BasicPaymentProduct
import com.squareup.picasso.Picasso

class PaymentProductAdapter(
    val onBasicPaymentProductClicked: ((BasicPaymentProduct) -> Unit),
    val onAccountOnFileClicked: ((AccountOnFile) -> Unit)

) : RecyclerView.Adapter<PaymentProductAdapter.PaymentProductViewHolder>() {

    var paymentProducts: List<Any> = emptyList()
        set(value) {
            field = value
            notifyItemRangeChanged(0, paymentProducts.size)
        }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): PaymentProductViewHolder {
        val itemBinding = ListitemPaymentProductBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return PaymentProductViewHolder(itemBinding)
    }

    override fun onBindViewHolder(
        holder: PaymentProductViewHolder,
        position: Int
    ) {
        holder.setIsRecyclable(false)
        when (val product = paymentProducts[position]) {
            is BasicPaymentProduct -> {
                holder.bindBasicPaymentProduct(product)
            }

            is AccountOnFile -> {
                val basicPaymentProduct =
                    paymentProducts.find {
                        it is BasicPaymentProduct && it.id == product.paymentProductId
                    } as? BasicPaymentProduct

                holder.bindAccountOnFile(product, basicPaymentProduct)
            }

            is String -> {
                holder.bindHeader(product)
            }
        }
    }

    override fun getItemCount(): Int {
        return paymentProducts.size
    }

    inner class PaymentProductViewHolder(
        private val binding: ListitemPaymentProductBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bindBasicPaymentProduct(basicPaymentProduct: BasicPaymentProduct) {
            binding.root.run {
                Picasso.get()
                    .load(basicPaymentProduct.logo)
                    .into(binding.ivPaymentProductLogo)
                binding.apply {
                    tvPaymentProductLabel.text =
                        basicPaymentProduct.label
                    paymentProductItem.setOnClickListener {
                        onBasicPaymentProductClicked.invoke(
                            basicPaymentProduct
                        )
                    }
                }
            }
        }

        fun bindAccountOnFile(
            accountOnFile: AccountOnFile,
            basicPaymentItem: BasicPaymentProduct?
        ) {
            itemView.run {
                basicPaymentItem?.let {
                    Picasso.get()
                        .load(basicPaymentItem.logo)
                        .into(binding.ivPaymentProductLogo)
                }
                binding.apply {
                    tvPaymentProductLabel.text = accountOnFile.label
                    paymentProductItem.setOnClickListener {
                        onAccountOnFileClicked.invoke(
                            accountOnFile
                        )
                    }
                }
            }
        }

        fun bindHeader(headerLabel: String) {
            itemView.run {
                binding.apply {
                    paymentProductItem.visibility = View.GONE
                    tvPaymentProductHeader.visibility = View.VISIBLE
                    tvPaymentProductHeader.text = headerLabel
                }
            }
        }
    }
}
