import React from 'react';

const UsedMark = () => {
  return (
    <section className="border-2 rounded-full w-[50px] h-[50px] flex justify-center items-center bg-[#D9D9D9]">
      <div className="border-1 rounded-full w-[40px] h-[40px] text-[11px] text-center content-center rotate-330 font-bold">
        <span>사용</span>
        <br />
        <span>완료</span>
      </div>
    </section>
  );
};

export default UsedMark;
