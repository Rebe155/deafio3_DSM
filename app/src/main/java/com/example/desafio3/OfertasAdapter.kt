package com.example.desafio3

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.desafio3.model.Job

class OfertasAdapter(
    private var jobs: List<Job>,
    private val onItemClick: (Job) -> Unit,
    private val onApplyClick: (Job) -> Unit
) : RecyclerView.Adapter<OfertasAdapter.JobViewHolder>() {

    class JobViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvJobTitle)
        val company: TextView = itemView.findViewById(R.id.tvCompany)
        val salary: TextView = itemView.findViewById(R.id.tvSalary)
        val description: TextView = itemView.findViewById(R.id.tvDescription)
        val btnAplicar: Button = itemView.findViewById(R.id.btnAplicar)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): JobViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_oferta, parent, false)
        return JobViewHolder(view)
    }

    override fun onBindViewHolder(holder: JobViewHolder, position: Int) {
        val job = jobs[position]
        holder.title.text = job.puesto
        holder.company.text = job.empresa
        holder.salary.text = "$${job.salario}"
        holder.description.text = job.descripcion

        holder.itemView.setOnClickListener {
            onItemClick(job)
        }

        holder.btnAplicar.setOnClickListener {
            onApplyClick(job)
        }
    }

    override fun getItemCount(): Int = jobs.size

    fun updateData(newJobs: List<Job>) {
        jobs = newJobs
        notifyDataSetChanged()
    }
}